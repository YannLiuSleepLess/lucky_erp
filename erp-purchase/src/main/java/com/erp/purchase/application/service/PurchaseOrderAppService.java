package com.erp.purchase.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.common.exception.BusinessException;
import com.erp.common.mq.EventMessagePublisher;
import com.erp.common.mq.RabbitMQConstants;
import com.erp.common.result.PageResult;
import com.erp.purchase.application.assembler.PurchaseOrderConvert;
import com.erp.purchase.constant.PurchaseApplyExecutionStatusConstant;
import com.erp.purchase.constant.PurchaseOrderStatusConstant;
import com.erp.purchase.domain.dto.*;
import com.erp.purchase.domain.dto.req.PurchaseOrderPageQueryReqDTO;
import com.erp.purchase.domain.entity.PurchaseApply;
import com.erp.purchase.domain.entity.PurchaseOrder;
import com.erp.purchase.domain.entity.PurchaseOrderItem;
import com.erp.purchase.domain.entity.StockIn;
import com.erp.purchase.domain.entity.valueobject.OrderInfo;
import com.erp.purchase.domain.event.PurchaseOrderAuditedEvent;
import com.erp.purchase.domain.repository.BasicDataRepository;
import com.erp.purchase.domain.repository.PurchaseApplyRepository;
import com.erp.purchase.domain.repository.PurchaseOrderRepository;
import com.erp.purchase.domain.repository.StockInRepository;
import com.erp.purchase.domain.service.StockInDomainService;
import com.erp.purchase.exception.PurchaseErrorCodeEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 采购订单应用服务
 * <p>提供采购订单的创建、更新、删除、查询、审核、拒绝和完成等业务操作</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PurchaseOrderAppService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PurchaseApplyRepository purchaseApplyRepository;
    private final StockInRepository stockInRepository;
    private final StockInDomainService stockInDomainService;
    private final BasicDataRepository basicDataRepository;
    private final EventMessagePublisher eventMessagePublisher;

    /**
     * 创建采购订单
     *
     * @param reqDTO 采购订单请求DTO
     * @throws BusinessException 当订单号重复、明细为空或物料-供应商关系无效时抛出业务异常
     */
    @Transactional(rollbackFor = Exception.class)
    public void createPurchaseOrder(PurchaseOrderReqDTO reqDTO) {
        // 校验订单号唯一性
        if (reqDTO.getOrderNo() != null && !reqDTO.getOrderNo().isEmpty()) {
            PurchaseOrder existing = purchaseOrderRepository.findByOrderNo(reqDTO.getOrderNo());
            if (existing != null) {
                throw new BusinessException(PurchaseErrorCodeEnum.PURCHASE_ORDER_NO_DUPLICATE);
            }
        }

        // 校验明细项
        if (reqDTO.getItems() == null || reqDTO.getItems().isEmpty()) {
            throw new BusinessException(PurchaseErrorCodeEnum.PURCHASE_ORDER_ITEMS_REQUIRED);
        }

        // 校验物料-供应商关系(手动创建时必须指定供应商)
        if (reqDTO.getSupplierId() == null) {
            throw new BusinessException(PurchaseErrorCodeEnum.PURCHASE_ORDER_SUPPLIER_REQUIRED);
        }

        // 填充供应商名称（冗余字段）
        fillSupplierName(reqDTO);

        // 提取所有物料ID
        List<Long> materialIds = reqDTO.getItems().stream()
                .map(item -> item.getMaterialId())
                .collect(Collectors.toList());

        // 通过领域服务批量校验物料-供应商关系
        List<Long> invalidMaterialIds = basicDataRepository.validateMaterialSupplier(materialIds, reqDTO.getSupplierId());
        if (invalidMaterialIds != null && !invalidMaterialIds.isEmpty()) {
            log.warn("订单中存在无效物料-供应商关系，物料IDs: {}", invalidMaterialIds);
            throw new BusinessException(PurchaseErrorCodeEnum.MATERIAL_SUPPLIER_INVALID);
        }

        // 业务逻辑：计算订单项的小计金额
        for (var item : reqDTO.getItems()) {
            if (item.getQuantity() != null && item.getUnitPrice() != null) {
                item.setSubtotal(item.getUnitPrice().multiply(item.getQuantity()));
            }
        }

        // 设置初始状态为待审核
        reqDTO.setStatus(PurchaseOrderStatusConstant.STATUS_DRAFT);

        PurchaseOrder purchaseOrder = PurchaseOrderConvert.INSTANCE.purchaseOrderReqDTOToEntityConvert(reqDTO);
        purchaseOrderRepository.save(purchaseOrder);
    }

    /**
     * 更新采购订单
     *
     * @param reqDTO 采购订单请求DTO
     * @throws BusinessException 当ID为空、采购订单不存在或已审核时抛出业务异常
     */
    @Transactional(rollbackFor = Exception.class)
    public void updatePurchaseOrder(PurchaseOrderReqDTO reqDTO) {
        if (reqDTO.getId() == null) {
            throw new BusinessException(PurchaseErrorCodeEnum.PURCHASE_ORDER_ID_REQUIRED);
        }

        PurchaseOrder existingOrder = purchaseOrderRepository.findById(reqDTO.getId());
        if (existingOrder == null) {
            throw new BusinessException(PurchaseErrorCodeEnum.PURCHASE_ORDER_NOT_FOUND);
        }

        // 已审核的订单不允许修改
        if (existingOrder.getOrderInfo() != null &&
                existingOrder.getOrderInfo().getStatus() != PurchaseOrderStatusConstant.STATUS_DRAFT) {
            throw new BusinessException(PurchaseErrorCodeEnum.PURCHASE_ORDER_ALREADY_AUDITED);
        }

        // 校验明细项
        if (reqDTO.getItems() == null || reqDTO.getItems().isEmpty()) {
            throw new BusinessException(PurchaseErrorCodeEnum.PURCHASE_ORDER_ITEMS_REQUIRED);
        }

        // 校验物料-供应商关系(如果修改了供应商)
        if (reqDTO.getSupplierId() != null) {
            List<Long> materialIds = reqDTO.getItems().stream()
                    .map(item -> item.getMaterialId())
                    .collect(Collectors.toList());

            List<Long> invalidMaterialIds = basicDataRepository.validateMaterialSupplier(materialIds, reqDTO.getSupplierId());
            if (invalidMaterialIds != null && !invalidMaterialIds.isEmpty()) {
                log.warn("订单中存在无效物料-供应商关系，物料IDs: {}", invalidMaterialIds);
                throw new BusinessException(PurchaseErrorCodeEnum.MATERIAL_SUPPLIER_INVALID);
            }

            // 填充供应商名称（冗余字段）
            fillSupplierName(reqDTO);
        }

        // 更新主表信息（保持原状态）
        OrderInfo newInfo = new OrderInfo(
                reqDTO.getOrderNo(),
                reqDTO.getPurchaseDate(),
                reqDTO.getSupplierId(),
                reqDTO.getSupplierName() != null ? reqDTO.getSupplierName() : existingOrder.getOrderInfo().getSupplierName(),
                existingOrder.getOrderInfo().getStatus(), // 保持原状态
                reqDTO.getTotalAmount(),
                reqDTO.getRemark(),
                existingOrder.getOrderInfo().getSourceApplyId() // 保持原来源申请单ID
        );
        existingOrder.updateOrderInfo(newInfo);

        // 更新明细项
        List<PurchaseOrderItem> items = reqDTO.getItems().stream()
                .map(PurchaseOrderConvert.INSTANCE::purchaseOrderItemReqDTOToEntity)
                .collect(Collectors.toList());
        existingOrder.setItems(items);

        purchaseOrderRepository.update(existingOrder);
    }

    /**
     * 删除采购订单
     *
     * @param id 采购订单ID
     * @throws BusinessException 当采购订单不存在时抛出业务异常
     */
    @Transactional(rollbackFor = Exception.class)
    public void deletePurchaseOrder(Long id) {
        PurchaseOrder purchaseOrder = purchaseOrderRepository.findById(id);
        if (purchaseOrder == null) {
            throw new BusinessException(PurchaseErrorCodeEnum.PURCHASE_ORDER_NOT_FOUND);
        }
        purchaseOrderRepository.deleteById(id);
    }

    /**
     * 根据ID查询采购订单
     *
     * @param id 采购订单ID
     * @return 采购订单响应DTO
     * @throws BusinessException 当采购订单不存在时抛出业务异常
     */
    @Transactional(readOnly = true)
    public PurchaseOrderRespDTO getPurchaseOrderById(Long id) {
        PurchaseOrder purchaseOrder = purchaseOrderRepository.findById(id);
        if (purchaseOrder == null) {
            throw new BusinessException(PurchaseErrorCodeEnum.PURCHASE_ORDER_NOT_FOUND);
        }

        // 转换为DTO
        PurchaseOrderRespDTO respDTO = PurchaseOrderConvert.INSTANCE.purchaseOrderToDTO(purchaseOrder);

        // 批量查询物料信息并填充到明细中
        if (respDTO.getItems() != null && !respDTO.getItems().isEmpty()) {
            List<Long> materialIds = respDTO.getItems().stream()
                    .map(PurchaseOrderItemRespDTO::getMaterialId)
                    .distinct()
                    .collect(Collectors.toList());

            Map<Long, MaterialInfoDTO> materialMap =
                    basicDataRepository.batchQueryMaterials(materialIds);

            // 填充物料信息
            for (PurchaseOrderItemRespDTO itemDTO : respDTO.getItems()) {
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
     * 查询所有采购订单列表
     *
     * @return 采购订单响应DTO列表
     */
    @Transactional(readOnly = true)
    public List<PurchaseOrderRespDTO> getPurchaseOrderList() {
        List<PurchaseOrder> orders = purchaseOrderRepository.findAll();
        return orders.stream()
                .map(PurchaseOrderConvert.INSTANCE::purchaseOrderToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 根据供应商ID查询采购订单列表
     *
     * @param supplierId 供应商ID
     * @return 采购订单响应DTO列表
     */
    @Transactional(readOnly = true)
    public List<PurchaseOrderRespDTO> getPurchaseOrdersBySupplierId(Long supplierId) {
        List<PurchaseOrder> orders = purchaseOrderRepository.findBySupplierId(supplierId);
        return orders.stream()
                .map(PurchaseOrderConvert.INSTANCE::purchaseOrderToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 根据状态查询采购订单列表
     *
     * @param status 订单状态
     * @return 采购订单响应DTO列表
     */
    @Transactional(readOnly = true)
    public List<PurchaseOrderRespDTO> getPurchaseOrdersByStatus(Integer status) {
        List<PurchaseOrder> orders = purchaseOrderRepository.findByStatus(status);
        return orders.stream()
                .map(PurchaseOrderConvert.INSTANCE::purchaseOrderToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 审核采购订单
     *
     * @param id          采购订单ID
     * @param warehouseId 目标仓库ID
     * @throws BusinessException 当采购订单不存在或仓库无效时抛出业务异常
     */
    @Transactional(rollbackFor = Exception.class)
    public void auditPurchaseOrder(Long id, Long warehouseId) {
        PurchaseOrder purchaseOrder = purchaseOrderRepository.findById(id);
        if (purchaseOrder == null) {
            throw new BusinessException(PurchaseErrorCodeEnum.PURCHASE_ORDER_NOT_FOUND);
        }

        purchaseOrder.audit();
        purchaseOrderRepository.update(purchaseOrder);

        // 校验并获取仓库名称
        String warehouseName = validateAndGetWarehouseName(warehouseId);

        // 审核通过后，自动创建采购入库单（待确认状态）
        StockIn stockIn = createStockInFromPurchaseOrder(purchaseOrder, warehouseId, warehouseName);

        // 发布采购订单审核通过事件到本地消息表（Outbox Pattern）
        List<PurchaseOrderItem> items = purchaseOrder.getItems();
        if (items == null || items.isEmpty()) {
            log.warn("采购订单审核通过但无明细项，orderId={}", id);
            items = new ArrayList<>();
        }

        // 构建事件明细项，包含批次号
        List<PurchaseOrderAuditedEvent.OrderItem> eventItems = items.stream()
                .map(item -> {
                    // 从刚创建的StockIn中获取对应物料的批次号
                    String batchNo = extractBatchNoFromStockIn(stockIn, item.getOrderItemInfo().getMaterialId());
                    return new PurchaseOrderAuditedEvent.OrderItem(
                            item.getOrderItemInfo().getMaterialId(),
                            item.getOrderItemInfo().getQuantity(),
                            item.getOrderItemInfo().getUnitPrice(),
                            item.getOrderItemInfo().getSubtotal(),
                            batchNo
                    );
                })
                .collect(Collectors.toList());

        PurchaseOrderAuditedEvent event = new PurchaseOrderAuditedEvent(
                purchaseOrder.getTenantId(),
                purchaseOrder.getId(),
                purchaseOrder.getOrderInfo().getOrderNo(),
                purchaseOrder.getOrderInfo().getSupplierId(),
                purchaseOrder.getOrderInfo().getSupplierName(),
                purchaseOrder.getOrderInfo().getTotalAmount(),
                stockIn.getStockInInfo().getWarehouseId(), // 从入库单中获取仓库ID
                stockIn.getStockInInfo().getWarehouseName(), // 从入库单中获取仓库名称
                eventItems
        );

        // 使用 Outbox Pattern 保存到本地消息表，由定时任务异步发送到 MQ
        eventMessagePublisher.publish(event, RabbitMQConstants.PURCHASE_ORDER_AUDITED_ROUTING_KEY);

        // 更新采购申请的执行状态
        updateApplyExecutionStatus(purchaseOrder.getOrderInfo().getSourceApplyId());
    }

    /**
     * 拒绝采购订单
     *
     * @param id 采购订单ID
     * @throws BusinessException 当采购订单不存在时抛出业务异常
     */
    @Transactional(rollbackFor = Exception.class)
    public void rejectPurchaseOrder(Long id) {
        PurchaseOrder purchaseOrder = purchaseOrderRepository.findById(id);
        if (purchaseOrder == null) {
            throw new BusinessException(PurchaseErrorCodeEnum.PURCHASE_ORDER_NOT_FOUND);
        }
        purchaseOrder.reject();
        purchaseOrderRepository.update(purchaseOrder);

        // 更新采购申请的执行状态
        updateApplyExecutionStatus(purchaseOrder.getOrderInfo().getSourceApplyId());
    }

    /**
     * 完成采购订单
     *
     * @param id 采购订单ID
     * @throws BusinessException 当采购订单不存在时抛出业务异常
     */
    @Transactional(rollbackFor = Exception.class)
    public void completePurchaseOrder(Long id) {
        PurchaseOrder purchaseOrder = purchaseOrderRepository.findById(id);
        if (purchaseOrder == null) {
            throw new BusinessException(PurchaseErrorCodeEnum.PURCHASE_ORDER_NOT_FOUND);
        }
        purchaseOrder.complete();
        purchaseOrderRepository.update(purchaseOrder);
    }

    /**
     * 分页查询采购订单
     * 支持按订单号（模糊）、供应商ID、订单状态进行组合查询
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 采购订单分页结果
     */
    @Transactional(readOnly = true)
    public PageResult<PurchaseOrderItemDTO> pageQuery(PurchaseOrderPageQueryReqDTO queryReqDTO) {
        // 调用仓储层进行分页查询，返回领域对象分页结果
        IPage<PurchaseOrder> entityPage = purchaseOrderRepository.pageQuery(queryReqDTO);

        // 应用层负责 Entity -> DTO 转换（使用MapStruct）
        List<PurchaseOrderItemDTO> dtoList = entityPage.getRecords().stream()
                .map(PurchaseOrderConvert.INSTANCE::purchaseOrderToDTO)
                .map(PurchaseOrderConvert.INSTANCE::purchaseOrderRespDTOToItemDTO)
                .collect(Collectors.toList());

        return PageResult.of(
                entityPage.getTotal(),
                entityPage.getPages(),
                (int) entityPage.getCurrent(),
                (int) entityPage.getSize(),
                dtoList
        );
    }

    /**
     * 根据采购订单创建采购入库单
     * <p>采购订单审核通过后，自动创建待确认状态的采购入库单</p>
     *
     * @param purchaseOrder 采购订单
     * @param warehouseId   目标仓库ID
     * @param warehouseName 仓库名称
     * @return 创建的采购入库单
     */
    private StockIn createStockInFromPurchaseOrder(PurchaseOrder purchaseOrder, Long warehouseId, String warehouseName) {
        try {
            // 调用领域服务创建入库单聚合根
            StockIn stockIn = stockInDomainService.createStockInFromPurchaseOrder(purchaseOrder, warehouseId, warehouseName);

            // 通过仓储保存入库单
            stockInRepository.save(stockIn);
            log.info("采购订单审核通过，自动创建采购入库单: stockInNo={}, purchaseOrderId={}, warehouseId={}",
                    stockIn.getStockInInfo().getStockInNo(), purchaseOrder.getId(), warehouseId);
            return stockIn;
        } catch (RuntimeException e) {
            log.error("创建采购入库单失败，purchaseOrderId={}", purchaseOrder.getId(), e);
            // 不抛出异常，避免影响采购订单审核流程
            // 可以通过定时任务补偿创建失败的入库单
            return null;
        }
    }

    /**
     * 从采购入库单中提取指定物料的批次号
     *
     * @param stockIn    采购入库单
     * @param materialId 物料ID
     * @return 批次号，未找到则返回null
     */
    private String extractBatchNoFromStockIn(StockIn stockIn, Long materialId) {
        if (stockIn == null || stockIn.getItems() == null) {
            return null;
        }
        return stockIn.getItems().stream()
                .filter(item -> item.getStockInItemInfo() != null
                        && item.getStockInItemInfo().getMaterialId().equals(materialId))
                .map(item -> item.getStockInItemInfo().getBatchNo())
                .findFirst()
                .orElse(null);
    }

    /**
     * 填充供应商名称（冗余字段）
     *
     * @param reqDTO 采购订单请求DTO
     */
    private void fillSupplierName(PurchaseOrderReqDTO reqDTO) {
        if (reqDTO.getSupplierId() != null) {
            String supplierName = basicDataRepository.getSupplierName(reqDTO.getSupplierId());
            if (supplierName != null) {
                reqDTO.setSupplierName(supplierName);
            }
        }
    }

    /**
     * 校验仓库ID并获取仓库名称
     *
     * @param warehouseId 仓库ID
     * @return 仓库名称
     * @throws BusinessException 当仓库ID无效时抛出业务异常
     */
    private String validateAndGetWarehouseName(Long warehouseId) {
        if (warehouseId == null) {
            throw new BusinessException(500, "目标仓库ID不能为空");
        }

        String warehouseName = basicDataRepository.getWarehouseName(warehouseId);
        if (warehouseName != null) {
            log.debug("查询到仓库名称: warehouseId={}, warehouseName={}", warehouseId, warehouseName);
            return warehouseName;
        } else {
            log.warn("查询仓库名称失败，warehouseId={}", warehouseId);
            throw new BusinessException(500, "仓库不存在或已禁用，warehouseId=" + warehouseId);
        }
    }

    /**
     * 更新采购申请的执行状态
     *
     * @param applyId 采购申请ID
     */
    private void updateApplyExecutionStatus(Long applyId) {
        if (applyId == null) {
            return; // 手动创建的订单，没有关联申请
        }

        PurchaseApply apply = purchaseApplyRepository.findById(applyId);
        if (apply == null) {
            return;
        }

        // 通过SQL聚合查询订单状态统计
        Map<String, Long> stats = purchaseOrderRepository.countOrderStatusByApplyId(applyId);
        long total = stats.get("totalCount");
        long audited = stats.get("auditedCount");
        long rejected = stats.get("rejectedCount");

        if (total == 0) {
            // 理论上不会发生，因为拆单时会创建订单
            apply.setExecutionStatus(PurchaseApplyExecutionStatusConstant.NOT_STARTED);
        } else {
            long draftCount = total - audited - rejected;

            if (draftCount == total) {
                // 全是草稿
                apply.setExecutionStatus(PurchaseApplyExecutionStatusConstant.NOT_STARTED);
            } else if (audited > 0 && draftCount > 0) {
                // 有通过+有草稿
                apply.setExecutionStatus(PurchaseApplyExecutionStatusConstant.IN_PROGRESS);
            } else if (audited == total) {
                // 全部通过
                apply.setExecutionStatus(PurchaseApplyExecutionStatusConstant.ALL_COMPLETED);
            } else if (audited > 0 && rejected > 0) {
                // 部分拒绝
                apply.setExecutionStatus(PurchaseApplyExecutionStatusConstant.PARTIAL_REJECTED);
            } else if (rejected == total) {
                // 全部拒绝
                apply.setExecutionStatus(PurchaseApplyExecutionStatusConstant.ALL_REJECTED);
            }
        }

        purchaseApplyRepository.update(apply);
        log.info("采购申请{}执行状态更新为: {}", applyId, apply.getExecutionStatus());
    }
}
