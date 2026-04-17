package com.erp.finance.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.common.exception.BusinessException;
import com.erp.common.mq.EventMessagePublisher;
import com.erp.common.mq.RabbitMQConstants;
import com.erp.common.result.PageResult;
import com.erp.common.tenant.TenantContextHolder;
import com.erp.finance.application.dto.req.AccountsPayablePageQueryReqDTO;
import com.erp.finance.application.dto.req.PaymentRecordPageQueryReqDTO;
import com.erp.finance.application.dto.resp.AccountsPayableItemDTO;
import com.erp.finance.application.dto.resp.PaymentRecordItemDTO;
import com.erp.finance.constant.FinanceStatusConstant;
import com.erp.finance.domain.entity.AccountsPayable;
import com.erp.finance.domain.entity.PaymentRecord;
import com.erp.finance.domain.event.PaymentCompletedEvent;
import com.erp.finance.domain.repository.AccountsPayableRepository;
import com.erp.finance.domain.repository.PaymentRecordRepository;
import com.erp.finance.domain.service.AccountsPayableCalculationService;
import com.erp.finance.exception.FinanceErrorCodeEnum;
import com.erp.finance.infrastructure.convert.AccountsPayablePageConvert;
import com.erp.finance.infrastructure.convert.PaymentRecordPageConvert;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 应付账款应用服务
 * <p>提供应付账款的生成、付款确认、查询等业务操作</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccountsPayableAppService {

    private final AccountsPayableRepository accountsPayableRepository;
    private final PaymentRecordRepository paymentRecordRepository;
    private final AccountsPayableCalculationService accountsPayableCalculationService;
    private final EventMessagePublisher eventMessagePublisher;

    /**
     * 生成应付账款（手动触发，用于Controller调用）
     * <p>注意：此方法需要从采购服务查询订单信息，当前为简化实现</p>
     *
     * @param purchaseOrderId 采购订单ID
     * @return 应付账款
     */
    @Transactional(rollbackFor = Exception.class)
    public AccountsPayable generateAccountsPayable(Long purchaseOrderId) {
        // TODO: 实际应该通过Feign调用采购服务获取订单信息
        // 这里暂时使用默认值，建议通过事件驱动方式创建应付账款
        Long tenantId = TenantContextHolder.getTenantId();
        AccountsPayable accountsPayable = accountsPayableCalculationService.generateAccountsPayable(
                purchaseOrderId, null, 0L, null, BigDecimal.ZERO, tenantId);
        accountsPayableCalculationService.calculatePayableAmountAndDueDate(accountsPayable);
        accountsPayable.setTenantId(tenantId);
        return accountsPayableRepository.save(accountsPayable);
    }

    /**
     * 生成应付账款（事件驱动，从事件中获取完整信息）
     * <p>由 PurchaseOrderAuditedEvent 事件触发，包含完整的订单信息</p>
     *
     * @param purchaseOrderId 采购订单ID
     * @param purchaseOrderNo 采购订单编号
     * @param supplierId      供应商ID
     * @param supplierName    供应商名称
     * @param totalAmount     订单总金额
     * @return 应付账款
     */
    @Transactional(rollbackFor = Exception.class)
    public AccountsPayable generateAccountsPayableFromEvent(Long purchaseOrderId, String purchaseOrderNo, Long supplierId, String supplierName, BigDecimal totalAmount) {
        Long tenantId = TenantContextHolder.getTenantId();

        // 幂等性检查：先查询是否已存在
        AccountsPayable existing = accountsPayableRepository.findByPurchaseOrderId(purchaseOrderId, tenantId);
        if (existing != null) {
            log.warn("应付账款已存在，跳过重复创建: purchaseOrderId={}, payableId={}", purchaseOrderId, existing.getId());
            return existing;
        }

        try {
            AccountsPayable accountsPayable = accountsPayableCalculationService.generateAccountsPayable(purchaseOrderId, purchaseOrderNo, supplierId, supplierName, totalAmount, tenantId);
            accountsPayableCalculationService.calculatePayableAmountAndDueDate(accountsPayable);
            accountsPayable.setTenantId(tenantId);
            return accountsPayableRepository.save(accountsPayable);
        } catch (org.springframework.dao.DuplicateKeyException e) {
            // 数据库唯一约束冲突，说明并发场景下已被其他线程创建
            log.warn("应付账款创建时发生唯一键冲突（并发场景），重新查询: purchaseOrderId={}", purchaseOrderId);
            AccountsPayable retryResult = accountsPayableRepository.findByPurchaseOrderId(purchaseOrderId, tenantId);
            if (retryResult == null) {
                log.error("唯一键冲突后未查询到应付账款，可能存在数据异常: purchaseOrderId={}", purchaseOrderId);
                throw new BusinessException(FinanceErrorCodeEnum.ACCOUNTS_PAYABLE_NOT_FOUND);
            }
            return retryResult;
        }
    }

    /**
     * 确认付款
     *
     * @param accountsPayableId 应付账款ID
     * @param paymentRecord     付款记录
     * @return 应付账款
     */
    @Transactional(rollbackFor = Exception.class)
    public AccountsPayable confirmPayment(Long accountsPayableId, PaymentRecord paymentRecord) {
        AccountsPayable accountsPayable = accountsPayableRepository.findById(accountsPayableId);
        if (accountsPayable == null) {
            throw new BusinessException(FinanceErrorCodeEnum.ACCOUNTS_PAYABLE_NOT_FOUND);
        }

        // 生成付款编号（如果前端未提供）
        if (paymentRecord.getPaymentInfo().getPaymentNo() == null || paymentRecord.getPaymentInfo().getPaymentNo().isEmpty()) {
            String paymentNo = "PAY" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
            paymentRecord.getPaymentInfo().setPaymentNo(paymentNo);
        }

        paymentRecord.setAccountsPayableId(accountsPayableId);
        paymentRecord.setTenantId(TenantContextHolder.getTenantId());
        accountsPayable.addPaymentRecord(paymentRecord);

        // 重新计算已付金额和未付金额
        var payableInfo = accountsPayable.getPayableInfo();
        BigDecimal currentPaidAmount = payableInfo.getPaidAmount() != null ? payableInfo.getPaidAmount() : BigDecimal.ZERO;
        BigDecimal paymentAmount = paymentRecord.getPaymentInfo().getPaymentAmount();

        // 累加已付金额
        payableInfo.setPaidAmount(currentPaidAmount.add(paymentAmount));

        // 重新计算未付金额 = 应付金额 - 已付金额
        payableInfo.setUnpaidAmount(payableInfo.getPayableAmount().subtract(payableInfo.getPaidAmount()));

        // 更新应付账款状态
        accountsPayableCalculationService.updatePayableStatus(accountsPayable);
        AccountsPayable result = accountsPayableRepository.update(accountsPayable);

        // 只有当应付账款全部付清时，才发布付款完成事件
        if (FinanceStatusConstant.STATUS_PAID == payableInfo.getStatus()) {
            PaymentCompletedEvent event = new PaymentCompletedEvent(
                    TenantContextHolder.getTenantId(),
                    accountsPayableId,
                    accountsPayable.getPayableInfo().getPurchaseOrderId(),
                    accountsPayable.getPayableInfo().getSupplierId(),
                    paymentRecord.getPaymentInfo().getPaymentAmount(),
                    paymentRecord.getPaymentInfo().getPaymentDate(),
                    paymentRecord.getPaymentInfo().getPaymentMethod()
            );
            eventMessagePublisher.publish(event, RabbitMQConstants.PAYMENT_COMPLETED_ROUTING_KEY);
            log.info("应付账款已全部付清，发布付款完成事件：应付账款ID={}", accountsPayableId);
        } else {
            log.info("应付账款部分付款，未发布付款完成事件：应付账款ID={}, 状态={}",
                    accountsPayableId, payableInfo.getStatus());
        }

        return result;
    }

    /**
     * 查询应付账款
     *
     * @param id 应付账款ID
     * @return 应付账款
     */
    public AccountsPayable getAccountsPayable(Long id) {
        return accountsPayableRepository.findById(id);
    }

    /**
     * 根据采购订单ID查询应付账款
     *
     * @param purchaseOrderId 采购订单ID
     * @return 应付账款
     */
    public AccountsPayable getAccountsPayableByPurchaseOrderId(Long purchaseOrderId) {
        Long tenantId = TenantContextHolder.getTenantId();
        return accountsPayableRepository.findByPurchaseOrderId(purchaseOrderId, tenantId);
    }

    /**
     * 根据供应商ID查询应付账款
     *
     * @param supplierId 供应商ID
     * @return 应付账款列表
     */
    public List<AccountsPayable> getAccountsPayableBySupplierId(Long supplierId) {
        Long tenantId = TenantContextHolder.getTenantId();
        return accountsPayableRepository.findBySupplierId(supplierId, tenantId);
    }

    /**
     * 查询所有应付账款
     *
     * @return 应付账款列表
     */
    public List<AccountsPayable> getAllAccountsPayable() {
        Long tenantId = TenantContextHolder.getTenantId();
        return accountsPayableRepository.findByTenantId(tenantId);
    }

    /**
     * 分页查询应付账款
     * <p>支持按应付账款编号（模糊）、供应商ID、采购订单ID、状态进行组合查询</p>
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 应付账款分页结果
     */
    @Transactional(readOnly = true)
    public PageResult<AccountsPayableItemDTO> pageQuery(AccountsPayablePageQueryReqDTO queryReqDTO) {
        // 调用仓储层进行分页查询
        IPage<AccountsPayable> accountsPayablePage = accountsPayableRepository.pageQuery(queryReqDTO);

        // 使用MapStruct转换应付账款列表
        List<AccountsPayableItemDTO> itemList = AccountsPayablePageConvert.INSTANCE.toItemListDTO(accountsPayablePage.getRecords());

        return PageResult.of(
                accountsPayablePage.getTotal(),
                accountsPayablePage.getPages(),
                (int) accountsPayablePage.getCurrent(),
                (int) accountsPayablePage.getSize(),
                itemList
        );
    }

    /**
     * 分页查询付款记录
     * <p>支持按付款单号（模糊）、供应商ID、付款方式、付款日期进行组合查询</p>
     * <p>先分页查询付款记录，再批量查询应付账款信息，最后组装返回</p>
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 付款记录分页结果
     */
    @Transactional(readOnly = true)
    public PageResult<PaymentRecordItemDTO> pageQueryPaymentRecords(PaymentRecordPageQueryReqDTO queryReqDTO) {
        Long tenantId = TenantContextHolder.getTenantId();

        // 1. 通过仓储层分页查询付款记录
        IPage<PaymentRecord> paymentRecordPage = paymentRecordRepository.pageQuery(queryReqDTO);

        // 2. 提取所有应付账款ID
        List<Long> accountsPayableIds = paymentRecordPage.getRecords().stream()
                .map(PaymentRecord::getAccountsPayableId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());

        // 3. 批量查询应付账款信息
        Map<Long, AccountsPayable> accountsPayableMap = Map.of();
        if (!accountsPayableIds.isEmpty()) {
            List<AccountsPayable> accountsPayables = accountsPayableRepository.findByIds(accountsPayableIds, tenantId);
            accountsPayableMap = accountsPayables.stream()
                    .collect(Collectors.toMap(AccountsPayable::getId, ap -> ap));
        }

        // 4. 转换为DTO并填充应付账款信息
        List<PaymentRecordItemDTO> itemDTOList = PaymentRecordPageConvert.INSTANCE
                .toItemListDTO(paymentRecordPage.getRecords());
        List<PaymentRecordItemDTO> filledList = PaymentRecordPageConvert.INSTANCE
                .fillAccountsPayableInfo(itemDTOList, accountsPayableMap);

        // 5. 如果指定了供应商ID，在内存中过滤（因为供应商ID在应付账款表中）
        if (queryReqDTO.getSupplierId() != null) {
            Long supplierId = queryReqDTO.getSupplierId();
            filledList = filledList.stream()
                    .filter(dto -> supplierId.equals(dto.getSupplierId()))
                    .collect(Collectors.toList());
        }

        // 6. 返回分页结果
        return PageResult.of(
                paymentRecordPage.getTotal(),
                paymentRecordPage.getPages(),
                (int) paymentRecordPage.getCurrent(),
                (int) paymentRecordPage.getSize(),
                filledList
        );
    }

    /**
     * 根据入库单确认事件调整应付账款
     * <p>当库存入库单确认后，根据实际入库数量调整应付账款金额</p>
     *
     * @param purchaseOrderId 采购订单ID
     * @param inboundItems    入库明细列表（包含实际入库数量和单价）
     */
    @Transactional(rollbackFor = Exception.class)
    public void adjustAccountsPayableByInbound(Long purchaseOrderId, List<Map<String, Object>> inboundItems) {
        Long tenantId = TenantContextHolder.getTenantId();

        // 1. 查询对应的应付账款
        AccountsPayable accountsPayable = accountsPayableRepository.findByPurchaseOrderId(purchaseOrderId, tenantId);
        if (accountsPayable == null) {
            log.warn("未找到采购订单 {} 对应的应付账款，跳过调整", purchaseOrderId);
            return;
        }

        // 2. 计算实际入库总金额
        BigDecimal actualTotalAmount = BigDecimal.ZERO;
        for (Map<String, Object> item : inboundItems) {
            BigDecimal quantity = parseBigDecimalValue(item.get("inboundQuantity"));
            BigDecimal unitPrice = parseBigDecimalValue(item.get("actualUnitPrice"));
            if (quantity != null && unitPrice != null) {
                actualTotalAmount = actualTotalAmount.add(quantity.multiply(unitPrice));
            }
        }

        // 3. 获取原应付金额
        BigDecimal originalPayableAmount = accountsPayable.getPayableInfo().getPayableAmount();

        // 4. 如果实际入库金额与应付金额不一致，则调整应付账款
        if (actualTotalAmount.compareTo(originalPayableAmount) != 0) {
            log.info("调整应付账款金额：采购订单ID={}, 原金额={}, 实际入库金额={}",
                    purchaseOrderId, originalPayableAmount, actualTotalAmount);

            // 5. 更新应付账款信息
            accountsPayableCalculationService.recalculatePayableAmount(accountsPayable, actualTotalAmount);
            accountsPayableRepository.update(accountsPayable);

            log.info("应付账款调整成功：应付账款ID={}, 新应付金额={}, 未付金额={}",
                    accountsPayable.getId(),
                    accountsPayable.getPayableInfo().getPayableAmount(),
                    accountsPayable.getPayableInfo().getUnpaidAmount());
        } else {
            log.debug("实际入库金额与应付金额一致，无需调整：采购订单ID={}", purchaseOrderId);
        }
    }

    /**
     * 安全解析 BigDecimal 值（兼容 String 和 Number 类型）
     *
     * @param value 待解析的值
     * @return BigDecimal 值，如果为 null 则返回 null
     */
    private BigDecimal parseBigDecimalValue(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return new BigDecimal(value.toString());
        }
        if (value instanceof String) {
            try {
                return new BigDecimal((String) value);
            } catch (NumberFormatException e) {
                log.warn("无法解析为 BigDecimal: {}", value);
                return null;
            }
        }
        log.warn("不支持的类型: {}", value.getClass().getName());
        return null;
    }
}