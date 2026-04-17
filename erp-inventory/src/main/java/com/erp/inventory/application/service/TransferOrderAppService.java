package com.erp.inventory.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import com.erp.inventory.application.assembler.TransferOrderConvert;
import com.erp.inventory.application.dto.TransferOrderReqDTO;
import com.erp.inventory.application.dto.TransferOrderRespDTO;
import com.erp.inventory.application.dto.req.TransferOrderPageQueryReqDTO;
import com.erp.inventory.domain.entity.TransferOrder;
import com.erp.inventory.domain.repository.TransferOrderRepository;
import com.erp.inventory.exception.InventoryErrorCodeEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 调拨单应用服务
 * <p>提供调拨单的创建、更新、删除、查询、确认和取消等业务操作</p>
 */
@Service
@RequiredArgsConstructor
public class TransferOrderAppService {

    private final TransferOrderRepository transferOrderRepository;

    @Transactional(rollbackFor = Exception.class)
    public void createTransferOrder(TransferOrderReqDTO reqDTO) {
        TransferOrder transferOrder = TransferOrderConvert.INSTANCE.transferOrderReqDTOToEntityConvert(reqDTO);
        if (transferOrder.getTransferInfo() != null) {
            transferOrder.updateTransferInfo(new com.erp.inventory.domain.entity.valueobject.TransferInfo(
                    transferOrder.getTransferInfo().getTransferNo(),
                    transferOrder.getTransferInfo().getTransferDate(),
                    transferOrder.getTransferInfo().getSourceWarehouseId(),
                    transferOrder.getTransferInfo().getTargetWarehouseId(),
                    1,
                    transferOrder.getTransferInfo().getRemark()
            ));
        }
        transferOrderRepository.save(transferOrder);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateTransferOrder(TransferOrderReqDTO reqDTO) {
        if (reqDTO.getId() == null) {
            throw new BusinessException(InventoryErrorCodeEnum.TRANSFER_ORDER_ID_REQUIRED.getCode(), InventoryErrorCodeEnum.TRANSFER_ORDER_ID_REQUIRED.getMessage());
        }
        TransferOrder existingOrder = transferOrderRepository.findById(reqDTO.getId());
        if (existingOrder == null) {
            throw new BusinessException(InventoryErrorCodeEnum.TRANSFER_ORDER_NOT_FOUND.getCode(), InventoryErrorCodeEnum.TRANSFER_ORDER_NOT_FOUND.getMessage());
        }

        TransferOrder updatedOrder = TransferOrderConvert.INSTANCE.transferOrderReqDTOToEntityConvert(reqDTO);
        if (updatedOrder.getTransferInfo() != null) {
            existingOrder.updateTransferInfo(updatedOrder.getTransferInfo());
        }
        existingOrder.setItems(updatedOrder.getItems());
        transferOrderRepository.update(existingOrder);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteTransferOrder(Long id) {
        TransferOrder transferOrder = transferOrderRepository.findById(id);
        if (transferOrder == null) {
            throw new BusinessException(InventoryErrorCodeEnum.TRANSFER_ORDER_NOT_FOUND.getCode(), InventoryErrorCodeEnum.TRANSFER_ORDER_NOT_FOUND.getMessage());
        }
        transferOrderRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public TransferOrderRespDTO getTransferOrderById(Long id) {
        TransferOrder transferOrder = transferOrderRepository.findById(id);
        if (transferOrder == null) {
            throw new BusinessException(InventoryErrorCodeEnum.TRANSFER_ORDER_NOT_FOUND.getCode(), InventoryErrorCodeEnum.TRANSFER_ORDER_NOT_FOUND.getMessage());
        }
        return TransferOrderConvert.INSTANCE.transferOrderToDTO(transferOrder);
    }

    @Transactional(readOnly = true)
    public List<TransferOrderRespDTO> getTransferOrderList() {
        List<TransferOrder> orders = transferOrderRepository.findAll();
        return orders.stream()
                .map(TransferOrderConvert.INSTANCE::transferOrderToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(rollbackFor = Exception.class)
    public void confirmTransferOrder(Long id) {
        TransferOrder transferOrder = transferOrderRepository.findById(id);
        if (transferOrder == null) {
            throw new BusinessException(InventoryErrorCodeEnum.TRANSFER_ORDER_NOT_FOUND.getCode(), InventoryErrorCodeEnum.TRANSFER_ORDER_NOT_FOUND.getMessage());
        }
        transferOrder.confirm();
        transferOrderRepository.update(transferOrder);
    }

    @Transactional(rollbackFor = Exception.class)
    public void cancelTransferOrder(Long id) {
        TransferOrder transferOrder = transferOrderRepository.findById(id);
        if (transferOrder == null) {
            throw new BusinessException(InventoryErrorCodeEnum.TRANSFER_ORDER_NOT_FOUND.getCode(), InventoryErrorCodeEnum.TRANSFER_ORDER_NOT_FOUND.getMessage());
        }
        transferOrder.cancel();
        transferOrderRepository.update(transferOrder);
    }

    /**
     * 分页查询调拨单
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 调拨单分页结果
     */
    @Transactional(readOnly = true)
    public PageResult<TransferOrderRespDTO> pageQueryTransferOrder(TransferOrderPageQueryReqDTO queryReqDTO) {
        IPage<TransferOrder> transferOrderPage = transferOrderRepository.pageQuery(queryReqDTO);

        // 转换为DTO列表
        List<TransferOrderRespDTO> respDTOList = transferOrderPage.getRecords().stream()
                .map(TransferOrderConvert.INSTANCE::transferOrderToDTO)
                .collect(Collectors.toList());

        // 构建统一分页返回结构
        return PageResult.of(
                transferOrderPage.getTotal(),
                transferOrderPage.getPages(),
                queryReqDTO.getPageNum(),
                queryReqDTO.getPageSize(),
                respDTOList
        );
    }
}
