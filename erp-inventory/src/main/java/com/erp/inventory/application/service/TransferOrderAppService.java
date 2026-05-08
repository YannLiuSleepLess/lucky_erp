package com.erp.inventory.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import com.erp.common.utils.BusinessNoGenerator;
import com.erp.inventory.application.assembler.TransferOrderConvert;
import com.erp.inventory.application.assembler.TransferOrderPageConvert;
import com.erp.inventory.constant.TransferStatusConstant;
import com.erp.inventory.domain.dto.*;
import com.erp.inventory.domain.dto.req.TransferOrderPageQueryReqDTO;
import com.erp.inventory.domain.dto.resp.TransferOrderItemDTO;
import com.erp.inventory.domain.entity.TransferOrder;
import com.erp.inventory.domain.repository.BasicDataRepository;
import com.erp.inventory.domain.repository.TransferOrderRepository;
import com.erp.inventory.exception.InventoryErrorCodeEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 调拨单应用服务
 * <p>提供调拨单的创建、更新、删除、查询、确认和取消等业务操作</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TransferOrderAppService {

    private final TransferOrderRepository transferOrderRepository;
    private final BusinessNoGenerator businessNoGenerator;
    private final com.erp.inventory.domain.service.InventoryChangeService inventoryChangeService;
    private final BasicDataRepository basicDataRepository;

    @Transactional(rollbackFor = Exception.class)
    public void createTransferOrder(TransferOrderReqDTO reqDTO) {
        // 在 DTO 层面补充系统字段
        reqDTO.setTransferNo(businessNoGenerator.generateTransferOrderNo());
        reqDTO.setStatus(TransferStatusConstant.STATUS_PENDING); // 默认状态：待确认

        // MapStruct 转换
        TransferOrder transferOrder = TransferOrderConvert.INSTANCE.transferOrderReqDTOToEntityConvert(reqDTO);

        transferOrderRepository.save(transferOrder);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateTransferOrder(TransferOrderReqDTO reqDTO) {
        if (reqDTO.getId() == null) {
            throw new BusinessException(InventoryErrorCodeEnum.TRANSFER_ORDER_ID_REQUIRED);
        }
        TransferOrder existingOrder = transferOrderRepository.findById(reqDTO.getId());
        if (existingOrder == null) {
            throw new BusinessException(InventoryErrorCodeEnum.TRANSFER_ORDER_NOT_FOUND);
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
            throw new BusinessException(InventoryErrorCodeEnum.TRANSFER_ORDER_NOT_FOUND);
        }
        transferOrderRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public TransferOrderRespDTO getTransferOrderById(Long id) {
        TransferOrder transferOrder = transferOrderRepository.findById(id);
        if (transferOrder == null) {
            throw new BusinessException(InventoryErrorCodeEnum.TRANSFER_ORDER_NOT_FOUND);
        }

        // 转换为DTO
        TransferOrderRespDTO respDTO = TransferOrderConvert.INSTANCE.transferOrderToDTO(transferOrder);

        // 批量查询物料信息并填充到明细中
        if (respDTO.getItems() != null && !respDTO.getItems().isEmpty()) {
            List<Long> materialIds = respDTO.getItems().stream()
                    .map(TransferOrderItemRespDTO::getMaterialId)
                    .distinct()
                    .collect(Collectors.toList());

            try {
                Map<Long, MaterialInfoDTO> materialMap =
                        basicDataRepository.batchQueryMaterials(materialIds);

                if (materialMap != null && !materialMap.isEmpty()) {
                    // 填充物料信息
                    for (TransferOrderItemRespDTO itemDTO : respDTO.getItems()) {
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
                log.warn("批量查询物料信息失败，调拨单ID: {}", id, e);
            }
        }

        return respDTO;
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
        // 1. CAS抢占式更新状态
        int affectedRows = transferOrderRepository.casUpdateStatus(
                id,
                TransferStatusConstant.STATUS_PENDING,
                TransferStatusConstant.STATUS_COMPLETED
        );

        if (affectedRows == 0) {
            log.warn("调拨单状态已被修改或不存在，跳过处理: id={}", id);
            return;
        }

        // 2. 重新查询完整的调拨单数据
        TransferOrder transferOrder = transferOrderRepository.findById(id);
        if (transferOrder == null) {
            throw new BusinessException(InventoryErrorCodeEnum.TRANSFER_ORDER_NOT_FOUND);
        }

        // 3. 应用层批量查询物料和仓库信息（用于填充库存冗余字段）
        List<Long> materialIds = transferOrder.getItems().stream()
                .map(item -> item.getTransferItemInfo().getMaterialId())
                .distinct()
                .collect(Collectors.toList());
        Long sourceWarehouseId = transferOrder.getTransferInfo().getSourceWarehouseId();
        Long targetWarehouseId = transferOrder.getTransferInfo().getTargetWarehouseId();

        Map<Long, MaterialInfoDTO> materialMap = basicDataRepository.batchQueryMaterials(materialIds);
        Map<Long, WarehouseInfoDTO> sourceWarehouseMap = basicDataRepository.batchQueryWarehouses(List.of(sourceWarehouseId));
        Map<Long, WarehouseInfoDTO> targetWarehouseMap = basicDataRepository.batchQueryWarehouses(List.of(targetWarehouseId));

        // 4. 执行库存变更：从源仓库减少库存，向目标仓库增加库存（传递冗余字段数据）
        inventoryChangeService.handleTransfer(transferOrder, materialMap, sourceWarehouseMap, targetWarehouseMap);
    }

    @Transactional(rollbackFor = Exception.class)
    public void cancelTransferOrder(Long id) {
        TransferOrder transferOrder = transferOrderRepository.findById(id);
        if (transferOrder == null) {
            throw new BusinessException(InventoryErrorCodeEnum.TRANSFER_ORDER_NOT_FOUND);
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
    public PageResult<TransferOrderItemDTO> pageQueryTransferOrder(TransferOrderPageQueryReqDTO queryReqDTO) {
        IPage<TransferOrder> transferOrderPage = transferOrderRepository.pageQuery(queryReqDTO);

        // 转换为DTO列表（不包含明细项）
        List<TransferOrderItemDTO> respDTOList = TransferOrderPageConvert.INSTANCE
                .transferOrderListToItemDTOList(transferOrderPage.getRecords());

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
