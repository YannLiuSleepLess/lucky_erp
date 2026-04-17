package com.erp.inventory.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import com.erp.inventory.application.assembler.OutboundOrderConvert;
import com.erp.inventory.application.assembler.OutboundOrderPageConvert;
import com.erp.inventory.application.dto.OutboundOrderReqDTO;
import com.erp.inventory.application.dto.OutboundOrderRespDTO;
import com.erp.inventory.application.dto.req.OutboundOrderPageQueryReqDTO;
import com.erp.inventory.application.dto.resp.OutboundOrderItemDTO;
import com.erp.inventory.domain.entity.OutboundOrder;
import com.erp.inventory.domain.repository.OutboundOrderRepository;
import com.erp.inventory.exception.InventoryErrorCodeEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 出库单应用服务
 * <p>提供出库单的创建、更新、删除、查询、确认和取消等业务操作</p>
 */
@Service
@RequiredArgsConstructor
public class OutboundOrderAppService {

    private final OutboundOrderRepository outboundOrderRepository;

    @Transactional(rollbackFor = Exception.class)
    public void createOutboundOrder(OutboundOrderReqDTO reqDTO) {
        OutboundOrder outboundOrder = OutboundOrderConvert.INSTANCE.outboundOrderReqDTOToEntityConvert(reqDTO);
        if (outboundOrder.getOutboundInfo() != null) {
            outboundOrder.updateOutboundInfo(new com.erp.inventory.domain.entity.valueobject.OutboundInfo(
                    outboundOrder.getOutboundInfo().getOutboundNo(),
                    outboundOrder.getOutboundInfo().getOutboundDate(),
                    outboundOrder.getOutboundInfo().getSaleOrderId(),
                    outboundOrder.getOutboundInfo().getWarehouseId(),
                    null, // totalAmount
                    1,
                    outboundOrder.getOutboundInfo().getRemark()
            ));
        }
        outboundOrderRepository.save(outboundOrder);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateOutboundOrder(OutboundOrderReqDTO reqDTO) {
        if (reqDTO.getId() == null) {
            throw new BusinessException(InventoryErrorCodeEnum.OUTBOUND_ORDER_ID_REQUIRED.getCode(), InventoryErrorCodeEnum.OUTBOUND_ORDER_ID_REQUIRED.getMessage());
        }
        OutboundOrder existingOrder = outboundOrderRepository.findById(reqDTO.getId());
        if (existingOrder == null) {
            throw new BusinessException(InventoryErrorCodeEnum.OUTBOUND_ORDER_NOT_FOUND.getCode(), InventoryErrorCodeEnum.OUTBOUND_ORDER_NOT_FOUND.getMessage());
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
            throw new BusinessException(InventoryErrorCodeEnum.OUTBOUND_ORDER_NOT_FOUND.getCode(), InventoryErrorCodeEnum.OUTBOUND_ORDER_NOT_FOUND.getMessage());
        }
        outboundOrderRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public OutboundOrderRespDTO getOutboundOrderById(Long id) {
        OutboundOrder outboundOrder = outboundOrderRepository.findById(id);
        if (outboundOrder == null) {
            throw new BusinessException(InventoryErrorCodeEnum.OUTBOUND_ORDER_NOT_FOUND.getCode(), InventoryErrorCodeEnum.OUTBOUND_ORDER_NOT_FOUND.getMessage());
        }
        return OutboundOrderConvert.INSTANCE.outboundOrderToDTO(outboundOrder);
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
        OutboundOrder outboundOrder = outboundOrderRepository.findById(id);
        if (outboundOrder == null) {
            throw new BusinessException(InventoryErrorCodeEnum.OUTBOUND_ORDER_NOT_FOUND.getCode(), InventoryErrorCodeEnum.OUTBOUND_ORDER_NOT_FOUND.getMessage());
        }
        outboundOrder.confirm();
        outboundOrderRepository.update(outboundOrder);
    }

    @Transactional(rollbackFor = Exception.class)
    public void cancelOutboundOrder(Long id) {
        OutboundOrder outboundOrder = outboundOrderRepository.findById(id);
        if (outboundOrder == null) {
            throw new BusinessException(InventoryErrorCodeEnum.OUTBOUND_ORDER_NOT_FOUND.getCode(), InventoryErrorCodeEnum.OUTBOUND_ORDER_NOT_FOUND.getMessage());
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
