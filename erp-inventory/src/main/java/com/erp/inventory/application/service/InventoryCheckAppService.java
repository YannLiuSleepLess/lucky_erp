package com.erp.inventory.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import com.erp.inventory.application.assembler.InventoryCheckConvert;
import com.erp.inventory.application.dto.InventoryCheckReqDTO;
import com.erp.inventory.application.dto.InventoryCheckRespDTO;
import com.erp.inventory.application.dto.req.InventoryCheckPageQueryReqDTO;
import com.erp.inventory.domain.entity.InventoryCheck;
import com.erp.inventory.domain.repository.InventoryCheckRepository;
import com.erp.inventory.exception.InventoryErrorCodeEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 库存盘点应用服务
 * <p>提供库存盘点的创建、更新、删除、查询和确认等业务操作</p>
 */
@Service
@RequiredArgsConstructor
public class InventoryCheckAppService {

    private final InventoryCheckRepository inventoryCheckRepository;

    @Transactional(rollbackFor = Exception.class)
    public void createInventoryCheck(InventoryCheckReqDTO reqDTO) {
        InventoryCheck inventoryCheck = InventoryCheckConvert.INSTANCE.inventoryCheckReqDTOToEntityConvert(reqDTO);
        if (inventoryCheck.getCheckInfo() != null) {
            inventoryCheck.updateCheckInfo(new com.erp.inventory.domain.entity.valueobject.CheckInfo(
                    inventoryCheck.getCheckInfo().getCheckNo(),
                    inventoryCheck.getCheckInfo().getCheckDate(),
                    inventoryCheck.getCheckInfo().getWarehouseId(),
                    1,
                    inventoryCheck.getCheckInfo().getRemark()
            ));
        }
        inventoryCheckRepository.save(inventoryCheck);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateInventoryCheck(InventoryCheckReqDTO reqDTO) {
        if (reqDTO.getId() == null) {
            throw new BusinessException(InventoryErrorCodeEnum.INVENTORY_CHECK_ID_REQUIRED.getCode(), InventoryErrorCodeEnum.INVENTORY_CHECK_ID_REQUIRED.getMessage());
        }
        InventoryCheck existingCheck = inventoryCheckRepository.findById(reqDTO.getId());
        if (existingCheck == null) {
            throw new BusinessException(InventoryErrorCodeEnum.INVENTORY_CHECK_NOT_FOUND.getCode(), InventoryErrorCodeEnum.INVENTORY_CHECK_NOT_FOUND.getMessage());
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
            throw new BusinessException(InventoryErrorCodeEnum.INVENTORY_CHECK_NOT_FOUND.getCode(), InventoryErrorCodeEnum.INVENTORY_CHECK_NOT_FOUND.getMessage());
        }
        inventoryCheckRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public InventoryCheckRespDTO getInventoryCheckById(Long id) {
        InventoryCheck inventoryCheck = inventoryCheckRepository.findById(id);
        if (inventoryCheck == null) {
            throw new BusinessException(InventoryErrorCodeEnum.INVENTORY_CHECK_NOT_FOUND.getCode(), InventoryErrorCodeEnum.INVENTORY_CHECK_NOT_FOUND.getMessage());
        }
        return InventoryCheckConvert.INSTANCE.inventoryCheckToDTO(inventoryCheck);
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
            throw new BusinessException(InventoryErrorCodeEnum.INVENTORY_CHECK_NOT_FOUND.getCode(), InventoryErrorCodeEnum.INVENTORY_CHECK_NOT_FOUND.getMessage());
        }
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
    public PageResult<InventoryCheckRespDTO> pageQueryInventoryCheck(InventoryCheckPageQueryReqDTO queryReqDTO) {
        IPage<InventoryCheck> inventoryCheckPage = inventoryCheckRepository.pageQuery(queryReqDTO);

        // 转换为DTO列表
        List<InventoryCheckRespDTO> respDTOList = inventoryCheckPage.getRecords().stream()
                .map(InventoryCheckConvert.INSTANCE::inventoryCheckToDTO)
                .collect(Collectors.toList());

        // 构建统一分页返回结构
        return PageResult.of(
                inventoryCheckPage.getTotal(),
                inventoryCheckPage.getPages(),
                queryReqDTO.getPageNum(),
                queryReqDTO.getPageSize(),
                respDTOList
        );
    }
}
