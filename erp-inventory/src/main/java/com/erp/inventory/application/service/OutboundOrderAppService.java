package com.erp.inventory.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.common.exception.BusinessException;
import com.erp.common.mq.EventMessagePublisher;
import com.erp.common.mq.RabbitMQConstants;
import com.erp.common.result.PageResult;
import com.erp.common.utils.BusinessNoGenerator;
import com.erp.inventory.application.assembler.OutboundOrderConvert;
import com.erp.inventory.application.assembler.OutboundOrderPageConvert;
import com.erp.inventory.constant.OutboundStatusConstant;
import com.erp.inventory.domain.dto.MaterialInfoDTO;
import com.erp.inventory.domain.dto.OutboundOrderItemRespDTO;
import com.erp.inventory.domain.dto.OutboundOrderReqDTO;
import com.erp.inventory.domain.dto.OutboundOrderRespDTO;
import com.erp.inventory.domain.dto.req.OutboundOrderPageQueryReqDTO;
import com.erp.inventory.domain.dto.resp.OutboundOrderItemDTO;
import com.erp.inventory.domain.entity.OutboundOrder;
import com.erp.inventory.domain.event.OutboundConfirmedEvent;
import com.erp.inventory.domain.repository.BasicDataRepository;
import com.erp.inventory.domain.repository.OutboundOrderRepository;
import com.erp.inventory.exception.InventoryErrorCodeEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 出库单应用服务
 * <p>提供出库单的创建、更新、删除、查询、确认和取消等业务操作</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OutboundOrderAppService {

    private final OutboundOrderRepository outboundOrderRepository;
    private final EventMessagePublisher eventMessagePublisher;
    private final com.erp.inventory.domain.service.InventoryChangeService inventoryChangeService;
    private final BusinessNoGenerator businessNoGenerator;
    private final BasicDataRepository basicDataRepository;

    @Transactional(rollbackFor = Exception.class)
    public void createOutboundOrder(OutboundOrderReqDTO reqDTO) {
        // 在 DTO 层面补充系统字段
        reqDTO.setOutboundNo(businessNoGenerator.generateStockOutNo());
        reqDTO.setStatus(OutboundStatusConstant.STATUS_PENDING);

        // MapStruct 转换
        OutboundOrder outboundOrder = OutboundOrderConvert.INSTANCE.outboundOrderReqDTOToEntityConvert(reqDTO);

        outboundOrderRepository.save(outboundOrder);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateOutboundOrder(OutboundOrderReqDTO reqDTO) {
        if (reqDTO.getId() == null) {
            throw new BusinessException(InventoryErrorCodeEnum.OUTBOUND_ORDER_ID_REQUIRED);
        }
        OutboundOrder existingOrder = outboundOrderRepository.findById(reqDTO.getId());
        if (existingOrder == null) {
            throw new BusinessException(InventoryErrorCodeEnum.OUTBOUND_ORDER_NOT_FOUND);
        }

        OutboundOrder updatedOrder = OutboundOrderConvert.INSTANCE.outboundOrderReqDTOToEntityConvert(reqDTO);
        if (updatedOrder.getOutboundInfo() != null) {
            existingOrder.updateOutboundInfo(updatedOrder.getOutboundInfo());
        }
        existingOrder.setItems(updatedOrder.getItems());
        outboundOrderRepository.update(existingOrder);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteOutboundOrder(Long id) {
        OutboundOrder outboundOrder = outboundOrderRepository.findById(id);
        if (outboundOrder == null) {
            throw new BusinessException(InventoryErrorCodeEnum.OUTBOUND_ORDER_NOT_FOUND);
        }
        outboundOrderRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public OutboundOrderRespDTO getOutboundOrderById(Long id) {
        OutboundOrder outboundOrder = outboundOrderRepository.findById(id);
        if (outboundOrder == null) {
            throw new BusinessException(InventoryErrorCodeEnum.OUTBOUND_ORDER_NOT_FOUND);
        }

        OutboundOrderRespDTO respDTO = OutboundOrderConvert.INSTANCE.outboundOrderToDTO(outboundOrder);

        // 通过Feign调用获取物料基础信息并回填到明细中
        fillMaterialInfo(respDTO);

        return respDTO;
    }

    /**
     * 回填物料基础信息到出库单明细
     * <p>只补充物料名称、规格、单位，不覆盖已有字段</p>
     *
     * @param respDTO 出库单响应DTO
     */
    private void fillMaterialInfo(OutboundOrderRespDTO respDTO) {
        if (respDTO == null || respDTO.getItems() == null || respDTO.getItems().isEmpty()) {
            return;
        }

        // 收集所有物料ID
        List<Long> materialIds = respDTO.getItems().stream()
                .map(OutboundOrderItemRespDTO::getMaterialId)
                .filter(materialId -> materialId != null)
                .distinct()
                .collect(Collectors.toList());

        if (materialIds.isEmpty()) {
            return;
        }

        // 批量查询物料信息
        Map<Long, MaterialInfoDTO> materialInfoMap = basicDataRepository.batchQueryMaterials(materialIds);

        if (materialInfoMap == null || materialInfoMap.isEmpty()) {
            return;
        }

        // 回填物料信息到每个明细项
        for (OutboundOrderItemRespDTO item : respDTO.getItems()) {
            if (item.getMaterialId() != null) {
                MaterialInfoDTO materialInfo = materialInfoMap.get(item.getMaterialId());

                if (materialInfo != null) {
                    // 只补充物料名称、规格、单位，不覆盖已有字段
                    if (item.getMaterialName() == null || item.getMaterialName().isEmpty()) {
                        item.setMaterialName(materialInfo.getMaterialName());
                    }
                    if (item.getSpec() == null || item.getSpec().isEmpty()) {
                        item.setSpec(materialInfo.getSpec());
                    }
                    if (item.getUnit() == null || item.getUnit().isEmpty()) {
                        item.setUnit(materialInfo.getUnit());
                    }
                }
            }
        }
    }

    @Transactional(readOnly = true)
    public List<OutboundOrderRespDTO> getOutboundOrderList() {
        List<OutboundOrder> orders = outboundOrderRepository.findAll();
        return orders.stream()
                .map(OutboundOrderConvert.INSTANCE::outboundOrderToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(rollbackFor = Exception.class)
    public void confirmOutboundOrder(Long id) {
        // 1. CAS抢占式更新状态
        int affectedRows = outboundOrderRepository.casUpdateStatus(
                id,
                OutboundStatusConstant.STATUS_PENDING,
                OutboundStatusConstant.STATUS_COMPLETED
        );

        if (affectedRows == 0) {
            log.warn("出库单状态已被修改或不存在，跳过处理: id={}", id);
            return;
        }

        // 2. 重新查询完整的出库单数据
        OutboundOrder outboundOrder = outboundOrderRepository.findById(id);
        if (outboundOrder == null) {
            throw new BusinessException(InventoryErrorCodeEnum.OUTBOUND_ORDER_NOT_FOUND);
        }

        // 3. 减少库存数量（执行实际的库存扣减）
        inventoryChangeService.handleOutbound(outboundOrder);

        // 4. 发布出库单确认事件（使用Outbox模式），包含出库时间
        List<OutboundConfirmedEvent.OutboundItem> items = outboundOrder.getItems().stream()
                .map(item -> new OutboundConfirmedEvent.OutboundItem(
                        item.getOutboundItemInfo().getMaterialId(),
                        item.getOutboundItemInfo().getOutboundQuantity(),
                        item.getOutboundItemInfo().getUnitPrice(),
                        item.getOutboundItemInfo().getSubtotal()
                ))
                .collect(Collectors.toList());

        OutboundConfirmedEvent event = new OutboundConfirmedEvent(
                outboundOrder.getTenantId(),
                outboundOrder.getId(),
                outboundOrder.getOutboundInfo().getSaleOrderId(),
                outboundOrder.getOutboundInfo().getWarehouseId(),
                outboundOrder.getOutboundInfo().getOutboundDate(),  // 从实体中获取出库时间
                items
        );
        eventMessagePublisher.publish(event, RabbitMQConstants.OUTBOUND_CONFIRMED_ROUTING_KEY);
    }

    @Transactional(rollbackFor = Exception.class)
    public void cancelOutboundOrder(Long id) {
        OutboundOrder outboundOrder = outboundOrderRepository.findById(id);
        if (outboundOrder == null) {
            throw new BusinessException(InventoryErrorCodeEnum.OUTBOUND_ORDER_NOT_FOUND);
        }
        outboundOrder.cancel();
        outboundOrderRepository.update(outboundOrder);
    }

    /**
     * 分页查询出库单
     * <p>
     * 支持按出库单号、销售订单ID、仓库ID、状态、日期范围组合条件查询
     * </p>
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 出库单分页结果
     */
    @Transactional(readOnly = true)
    public PageResult<OutboundOrderItemDTO> pageQuery(OutboundOrderPageQueryReqDTO queryReqDTO) {
        // 调用仓储层进行分页查询
        IPage<OutboundOrder> outboundOrderPage = outboundOrderRepository.pageQuery(queryReqDTO);

        // 使用MapStruct转换出库单列表
        List<OutboundOrderItemDTO> itemList = OutboundOrderPageConvert.INSTANCE.outboundOrderListToItemDTOList(outboundOrderPage.getRecords());

        return PageResult.of(
                outboundOrderPage.getTotal(),
                outboundOrderPage.getPages(),
                (int) outboundOrderPage.getCurrent(),
                (int) outboundOrderPage.getSize(),
                itemList
        );
    }
}
