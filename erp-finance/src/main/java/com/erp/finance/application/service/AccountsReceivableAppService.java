package com.erp.finance.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.common.exception.BusinessException;
import com.erp.common.mq.EventMessagePublisher;
import com.erp.common.mq.RabbitMQConstants;
import com.erp.common.result.PageResult;
import com.erp.common.tenant.TenantContextHolder;
import com.erp.common.utils.BusinessNoGenerator;
import com.erp.finance.application.assembler.AccountsReceivableStatisticsAssembler;
import com.erp.finance.constant.FinanceStatusConstant;
import com.erp.finance.domain.dto.req.AccountsReceivablePageQueryReqDTO;
import com.erp.finance.domain.dto.req.CollectionRecordPageQueryReqDTO;
import com.erp.finance.domain.dto.resp.AccountsReceivableItemDTO;
import com.erp.finance.domain.dto.resp.AccountsReceivableStatisticsDTO;
import com.erp.finance.domain.dto.resp.CollectionRecordItemDTO;
import com.erp.finance.domain.entity.AccountsReceivable;
import com.erp.finance.domain.entity.CollectionRecord;
import com.erp.finance.domain.entity.valueObject.AccountsReceivableStatistics;
import com.erp.finance.domain.entity.valueObject.CollectionInfo;
import com.erp.finance.domain.event.CollectionCompletedEvent;
import com.erp.finance.domain.repository.AccountsReceivableRepository;
import com.erp.finance.domain.repository.CollectionRecordRepository;
import com.erp.finance.domain.service.AccountsReceivableCalculationService;
import com.erp.finance.exception.FinanceErrorCodeEnum;
import com.erp.finance.infrastructure.convert.AccountsReceivablePageConvert;
import com.erp.finance.infrastructure.convert.CollectionRecordPageConvert;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 应收账款应用服务
 * <p>提供应收账款的生成、收款确认、查询等业务操作</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccountsReceivableAppService {

    private final AccountsReceivableRepository accountsReceivableRepository;
    private final AccountsReceivableCalculationService accountsReceivableCalculationService;
    private final BusinessNoGenerator businessNoGenerator;
    private final CollectionRecordRepository collectionRecordRepository;
    private final EventMessagePublisher eventMessagePublisher;

    /**
     * 生成应收账款
     *
     * @param saleOrderId 销售订单ID
     * @return 应收账款
     */
    @Transactional(rollbackFor = Exception.class)
    public AccountsReceivable generateAccountsReceivable(Long saleOrderId) {
        Long tenantId = TenantContextHolder.getTenantId();

        // 幂等性检查：先查询是否已存在
        AccountsReceivable existing = accountsReceivableRepository.findBySaleOrderId(saleOrderId, tenantId);
        if (existing != null) {
            log.warn("应收账款已存在，跳过重复创建: saleOrderId={}, receivableId={}", saleOrderId, existing.getId());
            return existing;
        }

        try {
            AccountsReceivable accountsReceivable = accountsReceivableCalculationService.generateAccountsReceivable(saleOrderId, tenantId);
            accountsReceivableCalculationService.calculateReceivableAmountAndDueDate(accountsReceivable);
            accountsReceivable.setTenantId(tenantId);
            return accountsReceivableRepository.save(accountsReceivable);
        } catch (org.springframework.dao.DuplicateKeyException e) {
            // 数据库唯一约束冲突，说明并发场景下已被其他线程创建
            log.warn("应收账款创建时发生唯一键冲突（并发场景），重新查询: saleOrderId={}", saleOrderId);
            AccountsReceivable retryResult = accountsReceivableRepository.findBySaleOrderId(saleOrderId, tenantId);
            if (retryResult == null) {
                log.error("唯一键冲突后未查询到应收账款，可能存在数据异常: saleOrderId={}", saleOrderId);
                throw new BusinessException(FinanceErrorCodeEnum.ACCOUNTS_RECEIVABLE_NOT_FOUND);
            }
            return retryResult;
        }
    }

    /**
     * 生成应收账款（事件驱动，从事件中获取完整信息）
     * <p>由 SaleOrderApprovedEvent 事件触发，包含完整的订单信息</p>
     *
     * @param saleOrderId  销售订单ID
     * @param orderNo      销售订单编号
     * @param customerId   客户ID
     * @param customerName 客户名称
     * @param totalAmount  订单总金额（从MQ事件中获取）
     * @return 应收账款
     */
    @Transactional(rollbackFor = Exception.class)
    public AccountsReceivable generateAccountsReceivableFromEvent(Long saleOrderId, String orderNo, Long customerId, String customerName, BigDecimal totalAmount) {
        Long tenantId = TenantContextHolder.getTenantId();

        // 幂等性检查：先查询是否已存在
        AccountsReceivable existing = accountsReceivableRepository.findBySaleOrderId(saleOrderId, tenantId);
        if (existing != null) {
            log.warn("应收账款已存在，跳过重复创建: saleOrderId={}, receivableId={}", saleOrderId, existing.getId());
            return existing;
        }

        try {
            AccountsReceivable accountsReceivable = accountsReceivableCalculationService
                    .generateAccountsReceivableFromEvent(saleOrderId, orderNo, customerId, customerName, totalAmount, tenantId);
            accountsReceivableCalculationService.calculateReceivableAmountAndDueDate(accountsReceivable);
            accountsReceivable.setTenantId(tenantId);
            return accountsReceivableRepository.save(accountsReceivable);
        } catch (org.springframework.dao.DuplicateKeyException e) {
            // 数据库唯一约束冲突，说明并发场景下已被其他线程创建
            log.warn("应收账款创建时发生唯一键冲突（并发场景），重新查询: saleOrderId={}", saleOrderId);
            AccountsReceivable retryResult = accountsReceivableRepository.findBySaleOrderId(saleOrderId, tenantId);
            if (retryResult == null) {
                log.error("唯一键冲突后未查询到应收账款，可能存在数据异常: saleOrderId={}", saleOrderId);
                throw new BusinessException(FinanceErrorCodeEnum.ACCOUNTS_RECEIVABLE_NOT_FOUND);
            }
            return retryResult;
        }
    }

    /**
     * 确认收款
     *
     * @param accountsReceivableId 应收账款ID
     * @param collectionRecord     收款记录
     * @return 应收账款
     */
    @Transactional(rollbackFor = Exception.class)
    public AccountsReceivable confirmCollection(Long accountsReceivableId, CollectionRecord collectionRecord) {
        AccountsReceivable accountsReceivable = accountsReceivableRepository.findById(accountsReceivableId);
        if (accountsReceivable == null) {
            throw new BusinessException(FinanceErrorCodeEnum.ACCOUNTS_RECEIVABLE_NOT_FOUND);
        }

        // 生成收款单号（如果前端未传）
        if (collectionRecord.getCollectionInfo() == null ||
                collectionRecord.getCollectionInfo().getCollectionNo() == null ||
                collectionRecord.getCollectionInfo().getCollectionNo().isEmpty()) {
            String collectionNo = businessNoGenerator.generateCollectionNo();
            CollectionInfo collectionInfo = collectionRecord.getCollectionInfo();
            if (collectionInfo == null) {
                collectionInfo = new CollectionInfo();
                collectionRecord.setCollectionInfo(collectionInfo);
            }
            collectionInfo.setCollectionNo(collectionNo);
            log.info("生成收款单号: {}", collectionNo);
        }

        collectionRecord.setAccountsReceivableId(accountsReceivableId);
        collectionRecord.setTenantId(TenantContextHolder.getTenantId());

        // 校验收款金额：收款金额必须大于0
        BigDecimal collectionAmount = collectionRecord.getCollectionInfo().getCollectionAmount();
        if (collectionAmount == null || collectionAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("收款金额必须大于0");
        }

        // 校验收款金额：收款金额 + 已收金额不能超过应收金额
        var receivableInfo = accountsReceivable.getReceivableInfo();
        BigDecimal currentCollectedAmount = receivableInfo.getCollectedAmount() != null ? receivableInfo.getCollectedAmount() : BigDecimal.ZERO;
        BigDecimal receivableAmount = receivableInfo.getReceivableAmount();
        BigDecimal totalCollectedAfterCollection = currentCollectedAmount.add(collectionAmount);

        if (totalCollectedAfterCollection.compareTo(receivableAmount) > 0) {
            throw new BusinessException("收款金额超出应收金额，应收金额: " + receivableAmount + "，已收金额: " + currentCollectedAmount + "，本次收款: " + collectionAmount);
        }

        accountsReceivable.addCollectionRecord(collectionRecord);

        // 累加已收金额
        receivableInfo.setCollectedAmount(totalCollectedAfterCollection);

        // 重新计算未收金额 = 应收金额 - 已收金额
        receivableInfo.setUncollectedAmount(receivableAmount.subtract(totalCollectedAfterCollection));

        accountsReceivableCalculationService.updateReceivableStatus(accountsReceivable);
        AccountsReceivable result = accountsReceivableRepository.update(accountsReceivable);

        // 只有当应收账款全部结清时，才发布收款完成事件
        if (FinanceStatusConstant.STATUS_PAID == receivableInfo.getStatus()) {
            CollectionCompletedEvent event = new CollectionCompletedEvent(
                    TenantContextHolder.getTenantId(),
                    accountsReceivableId,
                    accountsReceivable.getReceivableInfo().getSaleOrderId(),
                    accountsReceivable.getReceivableInfo().getCustomerId(),
                    collectionRecord.getCollectionInfo().getCollectionAmount(),
                    collectionRecord.getCollectionInfo().getCollectionDate(),
                    collectionRecord.getCollectionInfo().getCollectionMethod()
            );
            eventMessagePublisher.publish(event, RabbitMQConstants.COLLECTION_COMPLETED_ROUTING_KEY);
            log.info("应收账款已全部结清，发布收款完成事件：应收账款ID={}", accountsReceivableId);
        } else {
            log.info("应收账款部分收款，未发布收款完成事件：应收账款ID={}, 状态={}",
                    accountsReceivableId, receivableInfo.getStatus());
        }

        return result;
    }

    /**
     * 查询应收账款
     *
     * @param id 应收账款ID
     * @return 应收账款
     */
    public AccountsReceivable getAccountsReceivable(Long id) {
        return accountsReceivableRepository.findById(id);
    }

    /**
     * 根据销售订单ID查询应收账款
     *
     * @param saleOrderId 销售订单ID
     * @return 应收账款
     */
    public AccountsReceivable getAccountsReceivableBySaleOrderId(Long saleOrderId) {
        Long tenantId = TenantContextHolder.getTenantId();
        return accountsReceivableRepository.findBySaleOrderId(saleOrderId, tenantId);
    }

    /**
     * 根据客户ID查询应收账款
     *
     * @param customerId 客户ID
     * @return 应收账款列表
     */
    public List<AccountsReceivable> getAccountsReceivableByCustomerId(Long customerId) {
        Long tenantId = TenantContextHolder.getTenantId();
        return accountsReceivableRepository.findByCustomerId(customerId, tenantId);
    }

    /**
     * 查询所有应收账款
     *
     * @return 应收账款列表
     */
    public List<AccountsReceivable> getAllAccountsReceivable() {
        Long tenantId = TenantContextHolder.getTenantId();
        return accountsReceivableRepository.findByTenantId(tenantId);
    }

    /**
     * 分页查询应收账款
     * <p>支持按应收账款编号（模糊）、客户ID、销售订单ID、状态进行组合查询</p>
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 应收账款分页结果
     */
    @Transactional(readOnly = true)
    public PageResult<AccountsReceivableItemDTO> pageQuery(AccountsReceivablePageQueryReqDTO queryReqDTO) {
        // 调用仓储层进行分页查询
        IPage<AccountsReceivable> accountsReceivablePage = accountsReceivableRepository.pageQuery(queryReqDTO);

        // 使用MapStruct转换应收账款列表
        List<AccountsReceivableItemDTO> itemList = AccountsReceivablePageConvert.INSTANCE.toItemListDTO(accountsReceivablePage.getRecords());

        return PageResult.of(
                accountsReceivablePage.getTotal(),
                accountsReceivablePage.getPages(),
                (int) accountsReceivablePage.getCurrent(),
                (int) accountsReceivablePage.getSize(),
                itemList
        );
    }

    /**
     * 分页查询收款记录
     * <p>支持按收款单号（模糊）、客户ID、收款方式、收款日期进行组合查询</p>
     * <p>先分页查询收款记录，再批量查询应收账款信息，最后组装返回</p>
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 收款记录分页结果
     */
    @Transactional(readOnly = true)
    public PageResult<CollectionRecordItemDTO> pageQueryCollectionRecords(CollectionRecordPageQueryReqDTO queryReqDTO) {
        Long tenantId = TenantContextHolder.getTenantId();

        // 1. 通过仓储层分页查询收款记录
        IPage<CollectionRecord> collectionRecordPage = collectionRecordRepository.pageQuery(queryReqDTO);

        // 2. 提取所有应收账款ID
        List<Long> accountsReceivableIds = collectionRecordPage.getRecords().stream()
                .map(CollectionRecord::getAccountsReceivableId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());

        // 3. 批量查询应收账款信息
        Map<Long, AccountsReceivable> accountsReceivableMap = Map.of();
        if (!accountsReceivableIds.isEmpty()) {
            List<AccountsReceivable> accountsReceivables = accountsReceivableRepository.findByIds(accountsReceivableIds, tenantId);
            accountsReceivableMap = accountsReceivables.stream()
                    .collect(Collectors.toMap(AccountsReceivable::getId, ar -> ar));
        }

        // 4. 转换为DTO
        List<CollectionRecordItemDTO> itemDTOList = CollectionRecordPageConvert.INSTANCE
                .toItemListDTO(collectionRecordPage.getRecords());

        // 5. 填充应收账款关联信息（业务逻辑在应用服务层）
        final Map<Long, AccountsReceivable> receivableMap = accountsReceivableMap;
        itemDTOList.forEach(dto -> {
            if (dto.getAccountsReceivableId() != null) {
                AccountsReceivable accountsReceivable = receivableMap.get(dto.getAccountsReceivableId());
                if (accountsReceivable != null && accountsReceivable.getReceivableInfo() != null) {
                    dto.setReceivableNo(accountsReceivable.getReceivableInfo().getReceivableNo());
                    dto.setCustomerId(accountsReceivable.getReceivableInfo().getCustomerId());
                    dto.setCustomerName(accountsReceivable.getReceivableInfo().getCustomerName());
                }
            }
        });

        // 6. 如果指定了客户ID，在内存中过滤（因为客户ID在应收账款表中）
        if (queryReqDTO.getCustomerId() != null) {
            Long customerId = queryReqDTO.getCustomerId();
            itemDTOList = itemDTOList.stream()
                    .filter(dto -> customerId.equals(dto.getCustomerId()))
                    .collect(Collectors.toList());
        }

        // 7. 返回分页结果
        return PageResult.of(
                collectionRecordPage.getTotal(),
                collectionRecordPage.getPages(),
                (int) collectionRecordPage.getCurrent(),
                (int) collectionRecordPage.getSize(),
                itemDTOList
        );
    }

    /**
     * 根据出库单确认事件调整应收账款
     * <p>当库存出库单确认后，根据实际出库数量调整应收账款金额</p>
     * <p>幂等性保护：使用状态机验证，只有未结清状态的应收账款才能调整</p>
     *
     * @param saleOrderId   销售订单ID
     * @param outboundItems 出库明细列表（包含实际出库数量和单价）
     */
    @Transactional(rollbackFor = Exception.class)
    public void adjustAccountsReceivableByOutbound(Long saleOrderId, List<Map<String, Object>> outboundItems) {
        Long tenantId = TenantContextHolder.getTenantId();

        // 1. 查询对应的应收账款
        AccountsReceivable accountsReceivable = accountsReceivableRepository.findBySaleOrderId(saleOrderId, tenantId);
        if (accountsReceivable == null) {
            log.warn("未找到销售订单 {} 对应的应收账款，跳过调整", saleOrderId);
            return;
        }

        // 2. 状态机校验：只有未结清或部分结清的应收账款才能调整
        Integer currentStatus = accountsReceivable.getReceivableInfo().getStatus();
        if (currentStatus == null) {
            log.error("应收账款状态为空，saleOrderId={}", saleOrderId);
            return;
        }

        // 已结清的应收账款不允许再调整（幂等性保护）
        if (currentStatus == FinanceStatusConstant.STATUS_PAID) {
            log.warn("应收账款已结清，不允许调整: saleOrderId={}, receivableId={}, status={}",
                    saleOrderId, accountsReceivable.getId(), currentStatus);
            return;
        }

        // 只允许未结清和部分结清状态进行调整
        if (currentStatus != FinanceStatusConstant.STATUS_UNPAID &&
                currentStatus != FinanceStatusConstant.STATUS_PARTIAL) {
            log.warn("应收账款状态不允许调整: saleOrderId={}, receivableId={}, status={}",
                    saleOrderId, accountsReceivable.getId(), currentStatus);
            return;
        }

        // 3. 计算实际出库总金额
        BigDecimal actualTotalAmount = BigDecimal.ZERO;
        for (Map<String, Object> item : outboundItems) {
            BigDecimal quantity = parseBigDecimalValue(item.get("outboundQuantity"));
            BigDecimal unitPrice = parseBigDecimalValue(item.get("unitPrice"));
            if (quantity != null && unitPrice != null) {
                actualTotalAmount = actualTotalAmount.add(quantity.multiply(unitPrice));
            }
        }

        // 4. 获取原应收金额
        BigDecimal originalReceivableAmount = accountsReceivable.getReceivableInfo().getReceivableAmount();

        // 5. 如果实际出库金额与原应收金额不同，则重新计算
        if (actualTotalAmount.compareTo(originalReceivableAmount) != 0) {
            log.info("销售订单 {} 的应收账款需要调整：原应收金额={}, 实际出库金额={}",
                    saleOrderId, originalReceivableAmount, actualTotalAmount);

            // 6. 重新计算应收账款金额
            accountsReceivableCalculationService.recalculateReceivableAmount(accountsReceivable, actualTotalAmount);

            // 7. 更新应收账款
            accountsReceivableRepository.update(accountsReceivable);

            log.info("成功调整销售订单 {} 的应收账款：新应收金额={}", saleOrderId, actualTotalAmount);
        } else {
            log.debug("销售订单 {} 的应收账款无需调整", saleOrderId);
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

    /**
     * 获取应收账款统计数据
     * <p>统计应收总额、本月新增应收总额、已收总额、本月收款总额、未收总额、未收占比、逾期总额</p>
     * <p>优化：使用单次SQL聚合查询，提升性能</p>
     *
     * @return 应收账款统计数据
     */
    @Transactional(readOnly = true)
    public AccountsReceivableStatisticsDTO getStatistics() {
        Long tenantId = TenantContextHolder.getTenantId();

        // 1. 计算本月的开始和结束日期
        LocalDate now = LocalDate.now();
        LocalDate firstDayOfMonth = now.withDayOfMonth(1);
        LocalDate lastDayOfMonth = now.withDayOfMonth(now.lengthOfMonth());

        Date startDate = Date.from(firstDayOfMonth.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date endDate = Date.from(lastDayOfMonth.atTime(23, 59, 59).atZone(ZoneId.systemDefault()).toInstant());
        Date currentDate = new Date();

        // 2. 调用领域仓储接口获取统计数据（基础设施层自动完成PO→领域对象转换）
        AccountsReceivableStatistics statistics = accountsReceivableRepository.getStatistics(tenantId, startDate, endDate, currentDate);

        // 3. 单独查询本月收款总额（因为数据在collection_record表）
        BigDecimal monthlyCollectedAmount = collectionRecordRepository.sumMonthlyCollectedAmount(tenantId, startDate, endDate);

        // 4. 计算未收占比
        BigDecimal totalReceivableAmount = statistics.getTotalReceivableAmount();
        BigDecimal totalUncollectedAmount = statistics.getTotalUncollectedAmount();

        BigDecimal uncollectedRatio = BigDecimal.ZERO;
        if (totalReceivableAmount.compareTo(BigDecimal.ZERO) > 0) {
            uncollectedRatio = totalUncollectedAmount
                    .divide(totalReceivableAmount, 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
        }

        // 5. 使用Assembler将领域层值对象转换为应用层DTO
        AccountsReceivableStatisticsDTO result = AccountsReceivableStatisticsAssembler.INSTANCE.toDTO(statistics);

        // 6. 设置单独计算的字段（本月收款、未收占比）
        result.setMonthlyCollectedAmount(monthlyCollectedAmount != null ? monthlyCollectedAmount : BigDecimal.ZERO);
        result.setUncollectedRatio(uncollectedRatio);

        log.info("应收账款统计数据（优化版-2次SQL查询）：tenantId={}, 应收总额={}, 本月新增={}, 已收总额={}, 本月收款={}, 未收总额={}, 未收占比={}%, 逾期总额={}",
                tenantId, result.getTotalReceivableAmount(), result.getMonthlyNewReceivableAmount(),
                result.getTotalCollectedAmount(), result.getMonthlyCollectedAmount(),
                result.getTotalUncollectedAmount(), result.getUncollectedRatio(), result.getOverdueAmount());

        return result;
    }
}