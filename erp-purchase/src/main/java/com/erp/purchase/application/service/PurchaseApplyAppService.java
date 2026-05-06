package com.erp.purchase.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import com.erp.common.utils.BusinessNoGenerator;
import com.erp.purchase.application.assembler.PurchaseApplyConvert;
import com.erp.purchase.constant.PurchaseApplyExecutionStatusConstant;
import com.erp.purchase.constant.PurchaseApplyStatusConstant;
import com.erp.purchase.domain.dto.*;
import com.erp.purchase.domain.dto.req.PurchaseApplyPageQueryReqDTO;
import com.erp.purchase.domain.entity.PurchaseApply;
import com.erp.purchase.domain.entity.PurchaseApplyItem;
import com.erp.purchase.domain.entity.PurchaseOrder;
import com.erp.purchase.domain.entity.valueobject.ApplyInfo;
import com.erp.purchase.domain.repository.BasicDataRepository;
import com.erp.purchase.domain.repository.PurchaseApplyRepository;
import com.erp.purchase.domain.service.PurchaseApplyToOrderService;
import com.erp.purchase.exception.PurchaseErrorCodeEnum;
import com.erp.purchase.infrastructure.convert.PurchaseApplyPageConvert;
import com.erp.purchase.infrastructure.po.PurchaseApplyPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 采购申请应用服务
 * <p>提供采购申请的创建、更新、删除、查询、审核和拒绝等业务操作</p>
 */
@Service
@RequiredArgsConstructor
public class PurchaseApplyAppService {

    private final PurchaseApplyRepository purchaseApplyRepository;
    private final PurchaseApplyToOrderService purchaseApplyToOrderService;
    private final BusinessNoGenerator businessNoGenerator;
    private final BasicDataRepository basicDataRepository;

    /**
     * 创建采购申请
     *
     * @param reqDTO 采购申请创建请求DTO
     * @throws BusinessException 当明细为空时抛出业务异常
     */
    @Transactional(rollbackFor = Exception.class)
    public void createPurchaseApply(PurchaseApplyCreateReqDTO reqDTO) {
        // 校验明细项
        if (reqDTO.getItems() == null || reqDTO.getItems().isEmpty()) {
            throw new BusinessException(PurchaseErrorCodeEnum.PURCHASE_APPLY_ITEMS_REQUIRED);
        }

        // 生成申请单号（PA + 日期 + Redis自增序列号）
        String applyNo = businessNoGenerator.generatePurchaseApplyNo();

        // 设置申请日期为当前时间
        LocalDateTime applyDate = LocalDateTime.now();

        // 设置初始状态为待审核
        Integer auditStatus = PurchaseApplyStatusConstant.AUDIT_STATUS_PENDING;

        // 计算总金额（根据物料价格和数量）
        BigDecimal totalAmount = calculateTotalAmount(reqDTO.getItems());

        // 转换为实体并设置后端生成的字段
        PurchaseApply purchaseApply = PurchaseApplyConvert.INSTANCE.purchaseApplyCreateReqDTOToEntityConvert(reqDTO);

        // 设置后端生成的字段到值对象
        ApplyInfo applyInfo = new ApplyInfo(
                applyNo,
                applyDate,
                reqDTO.getApplicant(),
                reqDTO.getApplicantName(),
                auditStatus,
                totalAmount,
                reqDTO.getRemark()
        );
        purchaseApply.setApplyInfo(applyInfo);

        purchaseApplyRepository.save(purchaseApply);
    }

    /**
     * 更新采购申请
     * <p>不允许修改：申请单号、申请日期、审核状态；总金额根据明细项重新计算</p>
     *
     * @param reqDTO 采购申请更新请求DTO
     * @throws BusinessException 当ID为空、采购申请不存在或已审核时抛出业务异常
     */
    @Transactional(rollbackFor = Exception.class)
    public void updatePurchaseApply(PurchaseApplyUpdateReqDTO reqDTO) {
        if (reqDTO.getId() == null) {
            throw new BusinessException(PurchaseErrorCodeEnum.PURCHASE_APPLY_ID_REQUIRED);
        }

        PurchaseApply existingApply = purchaseApplyRepository.findById(reqDTO.getId());
        if (existingApply == null) {
            throw new BusinessException(PurchaseErrorCodeEnum.PURCHASE_APPLY_NOT_FOUND);
        }

        // 已审核的申请不允许修改
        if (existingApply.getApplyInfo() != null &&
                existingApply.getApplyInfo().getAuditStatus() != PurchaseApplyStatusConstant.AUDIT_STATUS_PENDING) {
            throw new BusinessException(PurchaseErrorCodeEnum.PURCHASE_APPLY_ALREADY_AUDITED);
        }

        // 校验明细项
        if (reqDTO.getItems() == null || reqDTO.getItems().isEmpty()) {
            throw new BusinessException(PurchaseErrorCodeEnum.PURCHASE_APPLY_ITEMS_REQUIRED);
        }

        // 获取原有的申请单号和申请日期（不允许修改）
        String applyNo = existingApply.getApplyInfo().getApplyNo();
        LocalDateTime applyDate = existingApply.getApplyInfo().getApplyDate();
        Integer auditStatus = existingApply.getApplyInfo().getAuditStatus(); // 保持原审核状态

        // 重新计算总金额（根据最新的明细项）
        BigDecimal totalAmount = calculateTotalAmountFromUpdate(reqDTO.getItems());

        // 更新主表信息（保留不可修改的字段）
        ApplyInfo newInfo = new ApplyInfo(
                applyNo,      // 保留原单号
                applyDate,    // 保留原申请日期
                reqDTO.getApplicant(),
                reqDTO.getApplicantName(),
                auditStatus,  // 保持原审核状态
                totalAmount,  // 后端重新计算
                reqDTO.getRemark()
        );
        existingApply.updateApplyInfo(newInfo);

        // 更新明细项：先转换DTO为实体，然后设置到聚合根
        List<PurchaseApplyItem> items = new ArrayList<>();
        for (var itemDTO : reqDTO.getItems()) {
            PurchaseApplyItem item = PurchaseApplyConvert.INSTANCE.purchaseApplyItemUpdateReqDTOToEntity(itemDTO);
            items.add(item);
        }
        existingApply.setItems(items);

        purchaseApplyRepository.update(existingApply);
    }

    /**
     * 计算创建时的总金额
     *
     * @param items 明细项列表
     * @return 总金额
     */
    private BigDecimal calculateTotalAmount(List<PurchaseApplyItemCreateReqDTO> items) {
        if (items == null || items.isEmpty()) {
            return BigDecimal.ZERO;
        }

        return items.stream()
                .map(item -> {
                    // 通过领域服务获取默认供应商ID
                    Long supplierId = basicDataRepository.getDefaultSupplierId(item.getMaterialId());
                    // 通过领域服务获取供应价格
                    BigDecimal unitPrice = supplierId != null
                            ? basicDataRepository.getSupplyPrice(item.getMaterialId(), supplierId)
                            : BigDecimal.ZERO;
                    // 应用层计算小计
                    BigDecimal quantity = item.getApplyQuantity() != null ? item.getApplyQuantity() : BigDecimal.ZERO;
                    return (unitPrice != null ? unitPrice : BigDecimal.ZERO).multiply(quantity);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 计算更新时的总金额
     *
     * @param items 明细项列表
     * @return 总金额
     */
    private BigDecimal calculateTotalAmountFromUpdate(List<PurchaseApplyItemUpdateReqDTO> items) {
        if (items == null || items.isEmpty()) {
            return BigDecimal.ZERO;
        }

        return items.stream()
                .map(item -> {
                    // 通过领域服务获取默认供应商ID
                    Long supplierId = basicDataRepository.getDefaultSupplierId(item.getMaterialId());
                    // 通过领域服务获取供应价格
                    BigDecimal unitPrice = supplierId != null
                            ? basicDataRepository.getSupplyPrice(item.getMaterialId(), supplierId)
                            : BigDecimal.ZERO;
                    // 应用层计算小计
                    BigDecimal quantity = item.getApplyQuantity() != null ? item.getApplyQuantity() : BigDecimal.ZERO;
                    return (unitPrice != null ? unitPrice : BigDecimal.ZERO).multiply(quantity);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 删除采购申请
     *
     * @param id 采购申请ID
     * @throws BusinessException 当采购申请不存在时抛出业务异常
     */
    @Transactional(rollbackFor = Exception.class)
    public void deletePurchaseApply(Long id) {
        PurchaseApply purchaseApply = purchaseApplyRepository.findById(id);
        if (purchaseApply == null) {
            throw new BusinessException(PurchaseErrorCodeEnum.PURCHASE_APPLY_NOT_FOUND);
        }
        purchaseApplyRepository.deleteById(id);
    }

    /**
     * 根据ID查询采购申请
     *
     * @param id 采购申请ID
     * @return 采购申请响应DTO
     * @throws BusinessException 当采购申请不存在时抛出业务异常
     */
    @Transactional(readOnly = true)
    public PurchaseApplyRespDTO getPurchaseApplyById(Long id) {
        PurchaseApply purchaseApply = purchaseApplyRepository.findById(id);
        if (purchaseApply == null) {
            throw new BusinessException(PurchaseErrorCodeEnum.PURCHASE_APPLY_NOT_FOUND);
        }

        // 转换为DTO
        PurchaseApplyRespDTO respDTO = PurchaseApplyConvert.INSTANCE.purchaseApplyToDTO(purchaseApply);

        // 批量查询物料信息并填充到明细中
        if (respDTO.getItems() != null && !respDTO.getItems().isEmpty()) {
            List<Long> materialIds = respDTO.getItems().stream()
                    .map(PurchaseApplyItemRespDTO::getMaterialId)
                    .distinct()
                    .collect(Collectors.toList());

            Map<Long, MaterialInfoDTO> materialMap =
                    basicDataRepository.batchQueryMaterials(materialIds);

            // 填充物料信息
            for (PurchaseApplyItemRespDTO itemDTO : respDTO.getItems()) {
                MaterialInfoDTO material = materialMap.get(itemDTO.getMaterialId());
                if (material != null) {
                    itemDTO.setMaterialCode(material.getMaterialCode());
                    itemDTO.setMaterialName(material.getMaterialName());
                    itemDTO.setSpecification(material.getSpec());
                    itemDTO.setUnit(material.getUnit());
                }
            }
        }

        return respDTO;
    }

    /**
     * 查询所有采购申请列表
     *
     * @return 采购申请响应DTO列表
     */
    @Transactional(readOnly = true)
    public List<PurchaseApplyRespDTO> getPurchaseApplyList() {
        List<PurchaseApply> applies = purchaseApplyRepository.findAll();
        return applies.stream()
                .map(PurchaseApplyConvert.INSTANCE::purchaseApplyToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 根据申请人查询采购申请列表
     *
     * @param applicant 申请人
     * @return 采购申请响应DTO列表
     */
    @Transactional(readOnly = true)
    public List<PurchaseApplyRespDTO> getPurchaseAppliesByApplicant(String applicant) {
        List<PurchaseApply> applies = purchaseApplyRepository.findByApplicant(applicant);
        return applies.stream()
                .map(PurchaseApplyConvert.INSTANCE::purchaseApplyToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 根据审核状态查询采购申请列表
     *
     * @param auditStatus 审核状态
     * @return 采购申请响应DTO列表
     */
    @Transactional(readOnly = true)
    public List<PurchaseApplyRespDTO> getPurchaseAppliesByAuditStatus(Integer auditStatus) {
        List<PurchaseApply> applies = purchaseApplyRepository.findByAuditStatus(auditStatus);
        return applies.stream()
                .map(PurchaseApplyConvert.INSTANCE::purchaseApplyToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 审核采购申请
     *
     * @param id 采购申请ID
     * @throws BusinessException 当采购申请不存在时抛出业务异常
     */
    @Transactional(rollbackFor = Exception.class)
    public void auditPurchaseApply(Long id) {
        PurchaseApply purchaseApply = purchaseApplyRepository.findById(id);
        if (purchaseApply == null) {
            throw new BusinessException(PurchaseErrorCodeEnum.PURCHASE_APPLY_NOT_FOUND);
        }
        purchaseApply.audit();
        // 初始化执行状态为未开始
        purchaseApply.setExecutionStatus(PurchaseApplyExecutionStatusConstant.NOT_STARTED);
        purchaseApplyRepository.update(purchaseApply);

        // 应用层批量查询供应商信息（用于填充订单冗余字段）
        List<Long> materialIds = purchaseApply.getItems().stream()
                .map(item -> item.getApplyItemInfo().getMaterialId())
                .distinct()
                .collect(Collectors.toList());

        // ✅ 优化：使用批量查询接口，一次性获取所有物料的默认供应信息
        Map<Long, DefaultSupplierInfoDTO> materialSupplierMap = basicDataRepository.batchGetDefaultSupplierInfo(materialIds);
        // 审核通过后,自动拆单生成采购订单（传递供应商信息）
        List<PurchaseOrder> orders = purchaseApplyToOrderService.convertToOrders(id, materialSupplierMap);
    }

    /**
     * 拒绝采购申请
     *
     * @param id 采购申请ID
     * @throws BusinessException 当采购申请不存在时抛出业务异常
     */
    @Transactional(rollbackFor = Exception.class)
    public void rejectPurchaseApply(Long id) {
        PurchaseApply purchaseApply = purchaseApplyRepository.findById(id);
        if (purchaseApply == null) {
            throw new BusinessException(PurchaseErrorCodeEnum.PURCHASE_APPLY_NOT_FOUND);
        }
        purchaseApply.reject();
        purchaseApplyRepository.update(purchaseApply);
    }

    /**
     * 分页查询采购申请
     * 支持按申请单号（模糊）、申请人（模糊）、审核状态进行组合查询
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 采购申请分页结果
     */
    @Transactional(readOnly = true)
    public PageResult<PurchaseApplyItemDTO> pageQuery(PurchaseApplyPageQueryReqDTO queryReqDTO) {
        // 调用仓储层进行分页查询，返回PO分页结果
        IPage<PurchaseApplyPO> poPage = purchaseApplyRepository.pageQuery(queryReqDTO);

        // 使用MapStruct转换PO列表为ItemDTO列表
        List<PurchaseApplyItemDTO> itemList = PurchaseApplyPageConvert.INSTANCE.poListToItemDTOList(poPage.getRecords());

        return PageResult.of(
                poPage.getTotal(),
                poPage.getPages(),
                (int) poPage.getCurrent(),
                (int) poPage.getSize(),
                itemList
        );
    }
}
