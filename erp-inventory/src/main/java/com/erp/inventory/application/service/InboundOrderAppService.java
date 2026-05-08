package com.erp.inventory.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.common.exception.BusinessException;
import com.erp.common.mq.EventMessagePublisher;
import com.erp.common.mq.RabbitMQConstants;
import com.erp.common.result.PageResult;
import com.erp.common.tenant.TenantContextHolder;
import com.erp.common.utils.BusinessNoGenerator;
import com.erp.inventory.application.assembler.InboundOrderConvert;
import com.erp.inventory.application.assembler.InboundOrderPageConvert;
import com.erp.inventory.constant.InboundStatusConstant;
import com.erp.inventory.domain.dto.*;
import com.erp.inventory.domain.dto.req.InboundOrderPageQueryReqDTO;
import com.erp.inventory.domain.dto.resp.InboundOrderItemDTO;
import com.erp.inventory.domain.entity.InboundOrder;
import com.erp.inventory.domain.event.InboundConfirmedEvent;
import com.erp.inventory.domain.repository.BasicDataRepository;
import com.erp.inventory.domain.repository.InboundOrderRepository;
import com.erp.inventory.domain.service.InventoryChangeService;
import com.erp.inventory.exception.InventoryErrorCodeEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 入库单应用服务
 * <p>提供入库单的创建、更新、删除、查询、确认和取消等业务操作</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InboundOrderAppService {

    private final InboundOrderRepository inboundOrderRepository;
    private final InventoryChangeService inventoryChangeService;
    private final EventMessagePublisher eventMessagePublisher;
    private final BasicDataRepository basicDataRepository;
    private final BusinessNoGenerator businessNoGenerator;

    @Transactional(rollbackFor = Exception.class)
    public void createInboundOrder(InboundOrderReqDTO reqDTO) {
        Long tenantId = TenantContextHolder.getTenantId();

        // 幂等性检查：根据采购订单ID查询是否已存在入库单
        if (reqDTO.getPurchaseOrderId() != null) {
            var existingOrders = inboundOrderRepository.findByPurchaseOrderId(reqDTO.getPurchaseOrderId());
            if (existingOrders != null && !existingOrders.isEmpty()) {
                log.warn("入库单已存在，跳过重复创建: purchaseOrderId={}, inboundNo={}",
                        reqDTO.getPurchaseOrderId(), existingOrders.get(0).getInboundInfo().getInboundNo());
                return;
            }
        }

        try {
            // 在 DTO 层面补充系统字段
            reqDTO.setInboundNo(businessNoGenerator.generateStockInNo());
            reqDTO.setStatus(InboundStatusConstant.STATUS_PENDING);

            // MapStruct 转换（会自动将 DTO 字段映射到值对象）
            InboundOrder inboundOrder = InboundOrderConvert.INSTANCE.inboundOrderReqDTOToEntityConvert(reqDTO);

            inboundOrderRepository.save(inboundOrder);
        } catch (org.springframework.dao.DuplicateKeyException e) {
            // 数据库唯一约束冲突（并发场景）
            log.warn("入库单创建时发生唯一键冲突（并发场景）: purchaseOrderId={}", reqDTO.getPurchaseOrderId());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateInboundOrder(InboundOrderReqDTO reqDTO) {
        if (reqDTO.getId() == null) {
            throw new BusinessException(InventoryErrorCodeEnum.INBOUND_ORDER_ID_REQUIRED);
        }
        InboundOrder existingOrder = inboundOrderRepository.findById(reqDTO.getId());
        if (existingOrder == null) {
            throw new BusinessException(InventoryErrorCodeEnum.INBOUND_ORDER_NOT_FOUND);
        }

        InboundOrder updatedOrder = InboundOrderConvert.INSTANCE.inboundOrderReqDTOToEntityConvert(reqDTO);
        if (updatedOrder.getInboundInfo() != null) {
            existingOrder.updateInboundInfo(updatedOrder.getInboundInfo());
        }
        existingOrder.setItems(updatedOrder.getItems());
        inboundOrderRepository.update(existingOrder);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteInboundOrder(Long id) {
        InboundOrder inboundOrder = inboundOrderRepository.findById(id);
        if (inboundOrder == null) {
            throw new BusinessException(InventoryErrorCodeEnum.INBOUND_ORDER_NOT_FOUND);
        }
        inboundOrderRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public InboundOrderRespDTO getInboundOrderById(Long id) {
        InboundOrder inboundOrder = inboundOrderRepository.findById(id);
        if (inboundOrder == null) {
            throw new BusinessException(InventoryErrorCodeEnum.INBOUND_ORDER_NOT_FOUND);
        }

        // 转换为DTO
        InboundOrderRespDTO respDTO = InboundOrderConvert.INSTANCE.inboundOrderToDTO(inboundOrder);

        // 批量查询物料信息并填充到明细中
        if (respDTO.getItems() != null && !respDTO.getItems().isEmpty()) {
            List<Long> materialIds = respDTO.getItems().stream()
                    .map(InboundOrderItemRespDTO::getMaterialId)
                    .distinct()
                    .collect(Collectors.toList());

            try {
                Map<Long, MaterialInfoDTO> materialMap =
                        basicDataRepository.batchQueryMaterials(materialIds);

                if (materialMap != null && !materialMap.isEmpty()) {
                    // 填充物料信息
                    for (InboundOrderItemRespDTO itemDTO : respDTO.getItems()) {
                        MaterialInfoDTO material = materialMap.get(itemDTO.getMaterialId());
                        if (material != null) {
                            itemDTO.setMaterialCode(material.getMaterialCode());
                            itemDTO.setMaterialName(material.getMaterialName());
                            itemDTO.setSpec(material.getSpec());
                            itemDTO.setUnit(material.getUnit());
                        }
                    }
                }
            } catch (RuntimeException e) {
                log.warn("批量查询物料信息失败，入库单ID: {}", id, e);
            }
        }

        return respDTO;
    }

    @Transactional(readOnly = true)
    public List<InboundOrderRespDTO> getInboundOrderList() {
        List<InboundOrder> orders = inboundOrderRepository.findAll();
        return orders.stream()
                .map(InboundOrderConvert.INSTANCE::inboundOrderToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(rollbackFor = Exception.class)
    public void confirmInboundOrder(Long id) {
        // 1. CAS抢占式更新状态
        int affectedRows = inboundOrderRepository.casUpdateStatus(
                id,
                InboundStatusConstant.STATUS_PENDING,
                InboundStatusConstant.STATUS_COMPLETED
        );

        if (affectedRows == 0) {
            log.warn("入库单状态已被修改或不存在，跳过处理: id={}", id);
            return;
        }

        // 2. 重新查询完整的入库单数据
        InboundOrder inboundOrder = inboundOrderRepository.findById(id);
        if (inboundOrder == null) {
            throw new BusinessException(InventoryErrorCodeEnum.INBOUND_ORDER_NOT_FOUND);
        }

        // 3. 应用层批量查询物料和仓库信息（用于填充库存冗余字段）
        List<Long> materialIds = inboundOrder.getItems().stream()
                .map(item -> item.getInboundItemInfo().getMaterialId())
                .distinct()
                .collect(Collectors.toList());
        Long warehouseId = inboundOrder.getInboundInfo().getWarehouseId();

        Map<Long, MaterialInfoDTO> materialMap = basicDataRepository.batchQueryMaterials(materialIds);
        Map<Long, WarehouseInfoDTO> warehouseMap = basicDataRepository.batchQueryWarehouses(List.of(warehouseId));

        // 4. 增加库存数量（传递冗余字段数据）
        inventoryChangeService.handleInbound(inboundOrder, materialMap, warehouseMap);

        // 5. 发布入库单确认事件（使用Outbox模式）
        List<InboundConfirmedEvent.InboundItem> items = inboundOrder.getItems().stream()
                .map(item -> new InboundConfirmedEvent.InboundItem(
                        item.getInboundItemInfo().getMaterialId(),
                        item.getInboundItemInfo().getInboundQuantity(),
                        item.getInboundItemInfo().getActualUnitPrice(),
                        item.getInboundItemInfo().getSubtotal()
                ))
                .collect(Collectors.toList());

        InboundConfirmedEvent event = new InboundConfirmedEvent(
                inboundOrder.getTenantId(),
                inboundOrder.getId(),
                inboundOrder.getInboundInfo().getPurchaseOrderId(),
                inboundOrder.getInboundInfo().getWarehouseId(),
                items
        );
        eventMessagePublisher.publish(event, RabbitMQConstants.INBOUND_CONFIRMED_ROUTING_KEY);
    }

    @Transactional(rollbackFor = Exception.class)
    public void cancelInboundOrder(Long id) {
        InboundOrder inboundOrder = inboundOrderRepository.findById(id);
        if (inboundOrder == null) {
            throw new BusinessException(InventoryErrorCodeEnum.INBOUND_ORDER_NOT_FOUND);
        }
        inboundOrder.cancel();
        inboundOrderRepository.update(inboundOrder);
    }

    /**
     * 分页查询入库单
     * <p>
     * 支持按入库单号、采购订单ID、仓库ID、状态、日期范围组合条件查询
     * </p>
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 入库单分页结果
     */
    @Transactional(readOnly = true)
    public PageResult<InboundOrderItemDTO> pageQuery(InboundOrderPageQueryReqDTO queryReqDTO) {
        // 调用仓储层进行分页查询
        IPage<InboundOrder> inboundOrderPage = inboundOrderRepository.pageQuery(queryReqDTO);

        // 使用MapStruct转换入库单列表
        List<InboundOrderItemDTO> itemList = InboundOrderPageConvert.INSTANCE.inboundOrderListToItemDTOList(inboundOrderPage.getRecords());

        return PageResult.of(
                inboundOrderPage.getTotal(),
                inboundOrderPage.getPages(),
                (int) inboundOrderPage.getCurrent(),
                (int) inboundOrderPage.getSize(),
                itemList
        );
    }
}
