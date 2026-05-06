package com.erp.inventory.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import com.erp.common.utils.BusinessNoGenerator;
import com.erp.inventory.application.assembler.InventoryCheckConvert;
import com.erp.inventory.constant.InventoryCheckStatusConstant;
import com.erp.inventory.domain.dto.*;
import com.erp.inventory.domain.dto.req.InventoryCheckPageQueryReqDTO;
import com.erp.inventory.domain.dto.resp.InventoryCheckPageDTO;
import com.erp.inventory.domain.entity.InventoryCheck;
import com.erp.inventory.domain.repository.BasicDataRepository;
import com.erp.inventory.domain.repository.InventoryCheckRepository;
import com.erp.inventory.domain.service.InventoryCheckService;
import com.erp.inventory.exception.InventoryErrorCodeEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 库存盘点应用服务
 * <p>提供库存盘点的创建、更新、删除、查询和确认等业务操作</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryCheckAppService {

    private final InventoryCheckRepository inventoryCheckRepository;
    private final BusinessNoGenerator businessNoGenerator;
    private final BasicDataRepository basicDataRepository;
    private final InventoryCheckService inventoryCheckService;

    @Transactional(rollbackFor = Exception.class)
    public void createInventoryCheck(InventoryCheckReqDTO reqDTO) {
        // 在 DTO 层面补充系统字段
        reqDTO.setCheckNo(businessNoGenerator.generateInventoryCheckNo());
        reqDTO.setStatus(1); // 默认状态：待确认

        // MapStruct 转换
        InventoryCheck inventoryCheck = InventoryCheckConvert.INSTANCE.inventoryCheckReqDTOToEntityConvert(reqDTO);

        inventoryCheckRepository.save(inventoryCheck);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateInventoryCheck(InventoryCheckReqDTO reqDTO) {
        if (reqDTO.getId() == null) {
            throw new BusinessException(InventoryErrorCodeEnum.INVENTORY_CHECK_ID_REQUIRED);
        }
        InventoryCheck existingCheck = inventoryCheckRepository.findById(reqDTO.getId());
        if (existingCheck == null) {
            throw new BusinessException(InventoryErrorCodeEnum.INVENTORY_CHECK_NOT_FOUND);
        }

        InventoryCheck updatedCheck = InventoryCheckConvert.INSTANCE.inventoryCheckReqDTOToEntityConvert(reqDTO);
        if (updatedCheck.getCheckInfo() != null) {
            existingCheck.updateCheckInfo(updatedCheck.getCheckInfo());
        }
        existingCheck.setItems(updatedCheck.getItems());
        inventoryCheckRepository.update(existingCheck);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteInventoryCheck(Long id) {
        InventoryCheck inventoryCheck = inventoryCheckRepository.findById(id);
        if (inventoryCheck == null) {
            throw new BusinessException(InventoryErrorCodeEnum.INVENTORY_CHECK_NOT_FOUND);
        }

        // 只有待确认状态的盘点单才能删除
        if (inventoryCheck.getCheckInfo() != null
                && inventoryCheck.getCheckInfo().getStatus() != null
                && inventoryCheck.getCheckInfo().getStatus() != InventoryCheckStatusConstant.STATUS_PENDING) {
            throw new BusinessException(InventoryErrorCodeEnum.INVENTORY_CHECK_CANNOT_DELETE);
        }

        inventoryCheckRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public InventoryCheckRespDTO getInventoryCheckById(Long id) {
        InventoryCheck inventoryCheck = inventoryCheckRepository.findById(id);
        if (inventoryCheck == null) {
            throw new BusinessException(InventoryErrorCodeEnum.INVENTORY_CHECK_NOT_FOUND);
        }

        // 转换为DTO
        InventoryCheckRespDTO respDTO = InventoryCheckConvert.INSTANCE.inventoryCheckToDTO(inventoryCheck);

        // 批量查询物料信息并填充到明细中
        if (respDTO.getItems() != null && !respDTO.getItems().isEmpty()) {
            List<Long> materialIds = respDTO.getItems().stream()
                    .map(InventoryCheckItemRespDTO::getMaterialId)
                    .distinct()
                    .collect(Collectors.toList());

            Map<Long, MaterialInfoDTO> materialMap = Map.of();
            if (!materialIds.isEmpty()) {
                try {
                    materialMap = basicDataRepository.batchQueryMaterials(List.copyOf(materialIds));
                } catch (RuntimeException e) {
                    log.warn("批量查询物料信息失败，盘点单ID: {}", id, e);
                }
            }

            // 填充物料信息
            for (InventoryCheckItemRespDTO itemDTO : respDTO.getItems()) {
                MaterialInfoDTO material = materialMap.get(itemDTO.getMaterialId());
                if (material != null) {
                    itemDTO.setMaterialCode(material.getMaterialCode());
                    itemDTO.setMaterialName(material.getMaterialName());
                    itemDTO.setSpec(material.getSpec());
                    itemDTO.setUnit(material.getUnit());
                }
            }
        }

        // 计算统计数据
        calculateStatisticsForDetail(inventoryCheck, respDTO);

        return respDTO;
    }

    @Transactional(readOnly = true)
    public List<InventoryCheckRespDTO> getInventoryCheckList() {
        List<InventoryCheck> checks = inventoryCheckRepository.findAll();
        return checks.stream()
                .map(InventoryCheckConvert.INSTANCE::inventoryCheckToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(rollbackFor = Exception.class)
    public void confirmInventoryCheck(Long id) {
        InventoryCheck inventoryCheck = inventoryCheckRepository.findById(id);
        if (inventoryCheck == null) {
            throw new BusinessException(InventoryErrorCodeEnum.INVENTORY_CHECK_NOT_FOUND);
        }

        // 1. 执行盘点（计算差异）
        inventoryCheckService.executeCheck(inventoryCheck);

        // 2. 应用层批量查询物料和仓库信息（用于填充库存冗余字段）
        List<Long> materialIds = inventoryCheck.getItems().stream()
                .map(item -> item.getCheckItemInfo().getMaterialId())
                .distinct()
                .collect(Collectors.toList());
        Long warehouseId = inventoryCheck.getCheckInfo().getWarehouseId();

        Map<Long, MaterialInfoDTO> materialMap = basicDataRepository.batchQueryMaterials(materialIds);
        Map<Long, WarehouseInfoDTO> warehouseMap = basicDataRepository.batchQueryWarehouses(List.of(warehouseId));

        // 3. 处理盘点差异（盘盈/盘亏），更新库存
        inventoryCheckService.handleDiff(inventoryCheck, materialMap, warehouseMap);

        // 4. 确认盘点单（更新状态）
        inventoryCheck.confirm();
        inventoryCheckRepository.update(inventoryCheck);
    }

    /**
     * 分页查询盘点单
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 盘点单分页结果
     */
    @Transactional(readOnly = true)
    public PageResult<InventoryCheckPageDTO> pageQueryInventoryCheck(InventoryCheckPageQueryReqDTO queryReqDTO) {
        IPage<InventoryCheck> inventoryCheckPage = inventoryCheckRepository.pageQuery(queryReqDTO);

        // 使用转换器转换基础字段
        List<InventoryCheckPageDTO> pageDTOList = inventoryCheckPage.getRecords().stream()
                .map(inventoryCheck -> {
                    InventoryCheckPageDTO dto = InventoryCheckConvert.INSTANCE.inventoryCheckToPageDTO(inventoryCheck);
                    // 业务逻辑：计算统计数据
                    calculateStatistics(inventoryCheck, dto);
                    return dto;
                })
                .collect(Collectors.toList());

        // 构建统一分页返回结构
        return PageResult.of(
                inventoryCheckPage.getTotal(),
                inventoryCheckPage.getPages(),
                queryReqDTO.getPageNum(),
                queryReqDTO.getPageSize(),
                pageDTOList
        );
    }

    /**
     * 计算盘点统计数据（业务逻辑）
     */
    private void calculateStatistics(InventoryCheck inventoryCheck, InventoryCheckPageDTO dto) {
        if (inventoryCheck.getItems() != null && !inventoryCheck.getItems().isEmpty()) {
            dto.setTotalItemCount(inventoryCheck.getItems().size());

            long profitCount = inventoryCheck.getItems().stream()
                    .filter(item -> item.getCheckItemInfo() != null
                            && item.getCheckItemInfo().getDifferenceQuantity() != null
                            && item.getCheckItemInfo().getDifferenceQuantity().compareTo(BigDecimal.ZERO) > 0)
                    .count();
            dto.setProfitItemCount((int) profitCount);

            long lossCount = inventoryCheck.getItems().stream()
                    .filter(item -> item.getCheckItemInfo() != null
                            && item.getCheckItemInfo().getDifferenceQuantity() != null
                            && item.getCheckItemInfo().getDifferenceQuantity().compareTo(BigDecimal.ZERO) < 0)
                    .count();
            dto.setLossItemCount((int) lossCount);
        } else {
            dto.setTotalItemCount(0);
            dto.setProfitItemCount(0);
            dto.setLossItemCount(0);
        }
    }

    /**
     * 计算盘点详情统计数据（业务逻辑）
     */
    private void calculateStatisticsForDetail(InventoryCheck inventoryCheck, InventoryCheckRespDTO dto) {
        if (inventoryCheck.getItems() != null && !inventoryCheck.getItems().isEmpty()) {
            dto.setTotalItemCount(inventoryCheck.getItems().size());

            long profitCount = inventoryCheck.getItems().stream()
                    .filter(item -> item.getCheckItemInfo() != null
                            && item.getCheckItemInfo().getDifferenceQuantity() != null
                            && item.getCheckItemInfo().getDifferenceQuantity().compareTo(BigDecimal.ZERO) > 0)
                    .count();
            dto.setProfitItemCount((int) profitCount);

            long lossCount = inventoryCheck.getItems().stream()
                    .filter(item -> item.getCheckItemInfo() != null
                            && item.getCheckItemInfo().getDifferenceQuantity() != null
                            && item.getCheckItemInfo().getDifferenceQuantity().compareTo(BigDecimal.ZERO) < 0)
                    .count();
            dto.setLossItemCount((int) lossCount);
        } else {
            dto.setTotalItemCount(0);
            dto.setProfitItemCount(0);
            dto.setLossItemCount(0);
        }
    }
}
