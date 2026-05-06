package com.erp.basic.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.basic.application.assembler.WarehouseConvert;
import com.erp.basic.application.assembler.WarehousePageConvert;
import com.erp.basic.domain.dto.WarehouseItemDTO;
import com.erp.basic.domain.dto.WarehouseReqDTO;
import com.erp.basic.domain.dto.WarehouseRespDTO;
import com.erp.basic.domain.dto.req.WarehousePageQueryReqDTO;
import com.erp.basic.domain.entity.Warehouse;
import com.erp.basic.domain.entity.valueobject.WarehouseInfo;
import com.erp.basic.domain.repository.WarehouseRepository;
import com.erp.basic.exception.BasicDataErrorCodeEnum;
import com.erp.common.constant.CommonStatusConstant;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 仓库应用服务
 * 负责仓库相关的业务流程编排
 *
 * @author ERP Team
 */
@Service
@RequiredArgsConstructor
public class WarehouseAppService {

    private final WarehouseRepository warehouseRepository;

    @Transactional(rollbackFor = Exception.class)
    public void createWarehouse(WarehouseReqDTO reqDTO) {
        Warehouse warehouse = WarehouseConvert.INSTANCE.warehouseReqDTOToEntityConvert(reqDTO);
        warehouse.setStatus(CommonStatusConstant.STATUS_ENABLED);
        warehouseRepository.save(warehouse);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateWarehouse(WarehouseReqDTO reqDTO) {
        if (reqDTO.getId() == null) {
            throw new BusinessException(BasicDataErrorCodeEnum.WAREHOUSE_ID_REQUIRED);
        }
        Warehouse existingWarehouse = warehouseRepository.findById(reqDTO.getId());
        if (existingWarehouse == null) {
            throw new BusinessException(BasicDataErrorCodeEnum.WAREHOUSE_NOT_FOUND);
        }

        // 获取现有的warehouseInfo以保持完整字段
        var existingInfo = existingWarehouse.getWarehouseInfo();
        WarehouseInfo newInfo = new WarehouseInfo(
                reqDTO.getWarehouseName() != null ? reqDTO.getWarehouseName() : existingInfo.getWarehouseName(),
                reqDTO.getWarehouseCode() != null ? reqDTO.getWarehouseCode() : existingInfo.getWarehouseCode(),
                reqDTO.getRegion() != null ? reqDTO.getRegion() : existingInfo.getRegion(),
                reqDTO.getAddress() != null ? reqDTO.getAddress() : existingInfo.getAddress(),
                reqDTO.getManager() != null ? reqDTO.getManager() : existingInfo.getManager(),
                reqDTO.getContactPhone() != null ? reqDTO.getContactPhone() : existingInfo.getContactPhone(),
                reqDTO.getStorageCapacity() != null ? reqDTO.getStorageCapacity() : existingInfo.getStorageCapacity(),
                reqDTO.getAllowNegativeInventory() != null ? reqDTO.getAllowNegativeInventory() : existingInfo.getAllowNegativeInventory()
        );
        existingWarehouse.updateInfo(newInfo);

        // 更新状态（如果提供了）
        if (reqDTO.getStatus() != null) {
            existingWarehouse.setStatus(reqDTO.getStatus());
        }

        warehouseRepository.update(existingWarehouse);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteWarehouse(Long id) {
        Warehouse warehouse = warehouseRepository.findById(id);
        if (warehouse == null) {
            throw new BusinessException(BasicDataErrorCodeEnum.WAREHOUSE_NOT_FOUND);
        }
        warehouseRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public WarehouseRespDTO getWarehouseById(Long id) {
        Warehouse warehouse = warehouseRepository.findById(id);
        if (warehouse == null) {
            throw new BusinessException(BasicDataErrorCodeEnum.WAREHOUSE_NOT_FOUND);
        }
        return WarehouseConvert.INSTANCE.warehouseToDTO(warehouse);
    }

    @Transactional(readOnly = true)
    public List<WarehouseRespDTO> getWarehouseList() {
        List<Warehouse> warehouses = warehouseRepository.findAll();
        return warehouses.stream()
                .map(WarehouseConvert.INSTANCE::warehouseToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<WarehouseRespDTO> getWarehousesByStatus(Integer status) {
        List<Warehouse> warehouses = warehouseRepository.findByStatus(status);
        return warehouses.stream()
                .map(WarehouseConvert.INSTANCE::warehouseToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<WarehouseRespDTO> getWarehousesByManagerId(Long managerId) {
        List<Warehouse> warehouses = warehouseRepository.findByManagerId(managerId);
        return warehouses.stream()
                .map(WarehouseConvert.INSTANCE::warehouseToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(rollbackFor = Exception.class)
    public void enableWarehouse(Long id) {
        Warehouse warehouse = warehouseRepository.findById(id);
        if (warehouse == null) {
            throw new BusinessException(BasicDataErrorCodeEnum.WAREHOUSE_NOT_FOUND);
        }
        warehouse.enable();
        warehouseRepository.update(warehouse);
    }

    @Transactional(rollbackFor = Exception.class)
    public void disableWarehouse(Long id) {
        Warehouse warehouse = warehouseRepository.findById(id);
        if (warehouse == null) {
            throw new BusinessException(BasicDataErrorCodeEnum.WAREHOUSE_NOT_FOUND);
        }
        warehouse.disable();
        warehouseRepository.update(warehouse);
    }

    /**
     * 分页查询仓库
     * 支持按仓库名称（模糊）、状态进行组合查询
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 仓库分页结果
     */
    @Transactional(readOnly = true)
    public PageResult<WarehouseItemDTO> pageQuery(WarehousePageQueryReqDTO queryReqDTO) {
        // 调用仓储层进行分页查询
        IPage<Warehouse> warehousePage = warehouseRepository.pageQuery(queryReqDTO);

        // 使用MapStruct转换仓库列表
        List<WarehouseItemDTO> itemList = WarehousePageConvert.INSTANCE.warehouseListToItemDTOList(warehousePage.getRecords());

        return PageResult.of(
                warehousePage.getTotal(),
                warehousePage.getPages(),
                (int) warehousePage.getCurrent(),
                (int) warehousePage.getSize(),
                itemList
        );
    }

    /**
     * 批量查询仓库信息（供其他服务调用）
     *
     * @param warehouseIds 仓库ID列表
     * @return Map<仓库ID, 仓库信息>
     */
    @Transactional(readOnly = true)
    public Map<Long, WarehouseInfoDTO> batchQueryWarehouses(List<Long> warehouseIds) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new HashMap<>();
        }

        Map<Long, WarehouseInfoDTO> result = new HashMap<>();
        for (Long warehouseId : warehouseIds) {
            Warehouse warehouse = warehouseRepository.findById(warehouseId);
            if (warehouse != null) {
                WarehouseInfoDTO dto = new WarehouseInfoDTO();
                dto.setId(warehouse.getId());
                dto.setWarehouseName(warehouse.getWarehouseInfo().getWarehouseName());
                dto.setWarehouseCode(warehouse.getWarehouseInfo().getWarehouseCode());
                result.put(warehouseId, dto);
            }
        }
        return result;
    }

    /**
     * 查询仓库名称（供其他服务调用）
     *
     * @param warehouseId 仓库ID
     * @return 仓库名称，未找到或已禁用则返回null
     */
    @Transactional(readOnly = true)
    public String getWarehouseName(Long warehouseId) {
        if (warehouseId == null) {
            return null;
        }
        Warehouse warehouse = warehouseRepository.findById(warehouseId);
        if (warehouse == null) {
            return null;
        }
        // 只返回启用状态的仓库名称
        if (warehouse.getStatus() != CommonStatusConstant.STATUS_ENABLED) {
            return null;
        }
        return warehouse.getWarehouseInfo().getWarehouseName();
    }

    /**
     * 根据关键字搜索仓库
     * 当关键字为空时返回最新20条仓库，传关键字时在仓库名称和仓库编码中模糊匹配（最多20条）
     *
     * @param keyword 搜索关键字
     * @return 仓库列表
     */
    @Transactional(readOnly = true)
    public List<WarehouseItemDTO> searchByKeyword(String keyword) {
        List<Warehouse> warehouses = warehouseRepository.searchByKeyword(keyword);
        return warehouses.stream()
                .map(WarehousePageConvert.INSTANCE::warehouseToItemDTO)
                .collect(Collectors.toList());
    }

    /**
     * 仓库信息DTO（简化版，用于批量查询）
     */
    @lombok.Data
    public static class WarehouseInfoDTO {
        private Long id;
        private String warehouseName;
        private String warehouseCode;
    }
}
