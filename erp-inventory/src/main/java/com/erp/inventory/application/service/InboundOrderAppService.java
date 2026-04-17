package com.erp.inventory.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.common.exception.BusinessException;
import com.erp.common.mq.EventMessagePublisher;
import com.erp.common.mq.RabbitMQConstants;
import com.erp.common.result.PageResult;
import com.erp.common.result.R;
import com.erp.inventory.application.assembler.InboundOrderConvert;
import com.erp.inventory.application.assembler.InboundOrderPageConvert;
import com.erp.inventory.application.dto.InboundOrderItemRespDTO;
import com.erp.inventory.application.dto.InboundOrderReqDTO;
import com.erp.inventory.application.dto.InboundOrderRespDTO;
import com.erp.inventory.application.dto.req.InboundOrderPageQueryReqDTO;
import com.erp.inventory.application.dto.resp.InboundOrderItemDTO;
import com.erp.inventory.domain.entity.InboundOrder;
import com.erp.inventory.domain.entity.valueobject.InboundInfo;
import com.erp.inventory.domain.event.InboundConfirmedEvent;
import com.erp.inventory.domain.repository.InboundOrderRepository;
import com.erp.inventory.domain.service.InventoryChangeService;
import com.erp.inventory.exception.InventoryErrorCodeEnum;
import com.erp.inventory.infrastructure.feign.BasicDataFeignClient;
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
    private final BasicDataFeignClient basicDataFeignClient;

    @Transactional(rollbackFor = Exception.class)
    public void createInboundOrder(InboundOrderReqDTO reqDTO) {
        Long tenantId = com.erp.common.tenant.TenantContextHolder.getTenantId();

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
            InboundOrder inboundOrder = InboundOrderConvert.INSTANCE.inboundOrderReqDTOToEntityConvert(reqDTO);
            if (inboundOrder.getInboundInfo() != null) {
                inboundOrder.updateInboundInfo(new InboundInfo(
                        inboundOrder.getInboundInfo().getInboundNo(),
                        inboundOrder.getInboundInfo().getInboundDate(),
                        inboundOrder.getInboundInfo().getPurchaseOrderId(),
                        inboundOrder.getInboundInfo().getPurchaseOrderNo(),
                        inboundOrder.getInboundInfo().getWarehouseId(),
                        inboundOrder.getInboundInfo().getWarehouseName(),
                        inboundOrder.getInboundInfo().getTotalAmount(), // ✅ 使用DTO传入的总金额
                        1,
                        inboundOrder.getInboundInfo().getRemark()
                ));
            }
            inboundOrderRepository.save(inboundOrder);
        } catch (org.springframework.dao.DuplicateKeyException e) {
            // 数据库唯一约束冲突（并发场景）
            log.warn("入库单创建时发生唯一键冲突（并发场景）: purchaseOrderId={}", reqDTO.getPurchaseOrderId());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateInboundOrder(InboundOrderReqDTO reqDTO) {
        if (reqDTO.getId() == null) {
            throw new BusinessException(InventoryErrorCodeEnum.INBOUND_ORDER_ID_REQUIRED.getCode(), InventoryErrorCodeEnum.INBOUND_ORDER_ID_REQUIRED.getMessage());
        }
        InboundOrder existingOrder = inboundOrderRepository.findById(reqDTO.getId());
        if (existingOrder == null) {
            throw new BusinessException(InventoryErrorCodeEnum.INBOUND_ORDER_NOT_FOUND.getCode(), InventoryErrorCodeEnum.INBOUND_ORDER_NOT_FOUND.getMessage());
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
            throw new BusinessException(InventoryErrorCodeEnum.INBOUND_ORDER_NOT_FOUND.getCode(), InventoryErrorCodeEnum.INBOUND_ORDER_NOT_FOUND.getMessage());
        }
        inboundOrderRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public InboundOrderRespDTO getInboundOrderById(Long id) {
        InboundOrder inboundOrder = inboundOrderRepository.findById(id);
        if (inboundOrder == null) {
            throw new BusinessException(InventoryErrorCodeEnum.INBOUND_ORDER_NOT_FOUND.getCode(), InventoryErrorCodeEnum.INBOUND_ORDER_NOT_FOUND.getMessage());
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
                R<Map<Long, BasicDataFeignClient.MaterialInfoDTO>> result =
                        basicDataFeignClient.batchQueryMaterials(materialIds);

                if (result != null && result.getCode() == 200 && result.getData() != null) {
                    Map<Long, BasicDataFeignClient.MaterialInfoDTO> materialMap = result.getData();

                    // 填充物料信息
                    for (InboundOrderItemRespDTO itemDTO : respDTO.getItems()) {
                        BasicDataFeignClient.MaterialInfoDTO material = materialMap.get(itemDTO.getMaterialId());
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
        InboundOrder inboundOrder = inboundOrderRepository.findById(id);
        if (inboundOrder == null) {
            throw new BusinessException(InventoryErrorCodeEnum.INBOUND_ORDER_NOT_FOUND.getCode(), InventoryErrorCodeEnum.INBOUND_ORDER_NOT_FOUND.getMessage());
        }

        // 1. 更新入库单状态为已完成
        inboundOrder.confirm();
        inboundOrderRepository.update(inboundOrder);

        // 2. 增加库存数量
        inventoryChangeService.handleInbound(inboundOrder);

        // 3. 发布入库单确认事件（使用Outbox模式）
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
            throw new BusinessException(InventoryErrorCodeEnum.INBOUND_ORDER_NOT_FOUND.getCode(), InventoryErrorCodeEnum.INBOUND_ORDER_NOT_FOUND.getMessage());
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
