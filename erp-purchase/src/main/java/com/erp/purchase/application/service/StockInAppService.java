package com.erp.purchase.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import com.erp.purchase.application.assembler.StockInConvert;
import com.erp.purchase.application.dto.StockInItemDTO;
import com.erp.purchase.application.dto.StockInItemRespDTO;
import com.erp.purchase.application.dto.StockInReqDTO;
import com.erp.purchase.application.dto.StockInRespDTO;
import com.erp.purchase.application.dto.req.StockInPageQueryReqDTO;
import com.erp.purchase.constant.StockInStatusConstant;
import com.erp.purchase.domain.entity.StockIn;
import com.erp.purchase.domain.entity.valueobject.StockInInfo;
import com.erp.purchase.domain.repository.StockInRepository;
import com.erp.purchase.domain.service.MaterialSupplierDomainService;
import com.erp.purchase.exception.PurchaseErrorCodeEnum;
import com.erp.purchase.infrastructure.convert.StockInPageConvert;
import com.erp.purchase.infrastructure.po.StockInPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 采购入库单应用服务
 * <p>提供采购入库单的创建、更新、删除、查询、确认、完成和取消等业务操作</p>
 *
 * @author ERP Team
 */
@Service
@RequiredArgsConstructor
public class StockInAppService {

    private final StockInRepository stockInRepository;
    private final MaterialSupplierDomainService materialSupplierDomainService;

    /**
     * 创建采购入库单
     *
     * @param reqDTO 采购入库单请求DTO
     * @throws BusinessException 当明细为空时抛出业务异常
     */
    @Transactional(rollbackFor = Exception.class)
    public void createStockIn(StockInReqDTO reqDTO) {
        // 校验明细项
        if (reqDTO.getItems() == null || reqDTO.getItems().isEmpty()) {
            throw new BusinessException(PurchaseErrorCodeEnum.PARAMETER_ERROR.getCode(), "入库明细不能为空");
        }

        StockIn stockIn = StockInConvert.INSTANCE.stockInReqDTOToEntityConvert(reqDTO);
        stockInRepository.save(stockIn);
    }

    /**
     * 更新采购入库单
     *
     * @param reqDTO 采购入库单请求DTO
     * @throws BusinessException 当ID为空、入库单不存在或已确认时抛出业务异常
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateStockIn(StockInReqDTO reqDTO) {
        if (reqDTO.getId() == null) {
            throw new BusinessException(PurchaseErrorCodeEnum.PARAMETER_ERROR.getCode(), "入库单ID不能为空");
        }

        StockIn existingStockIn = stockInRepository.findById(reqDTO.getId());
        if (existingStockIn == null) {
            throw new BusinessException(PurchaseErrorCodeEnum.PARAMETER_ERROR.getCode(), "入库单不存在");
        }

        // 已确认的入库单不允许修改（状态为2-已确认及以上）
        if (existingStockIn.getStockInInfo() != null &&
                existingStockIn.getStockInInfo().getStatus() != null &&
                existingStockIn.getStockInInfo().getStatus() >= StockInStatusConstant.STATUS_CONFIRMED) {
            throw new BusinessException(PurchaseErrorCodeEnum.PARAMETER_ERROR.getCode(), "入库单已确认，不允许修改");
        }

        // 校验明细项
        if (reqDTO.getItems() == null || reqDTO.getItems().isEmpty()) {
            throw new BusinessException(PurchaseErrorCodeEnum.PARAMETER_ERROR.getCode(), "入库明细不能为空");
        }

        // 更新主表信息（保持原状态）
        StockInInfo newInfo = new StockInInfo(
                reqDTO.getStockInNo(),
                reqDTO.getStockInDate(),
                reqDTO.getSupplierId(),
                reqDTO.getSupplierName() != null ? reqDTO.getSupplierName() : existingStockIn.getStockInInfo().getSupplierName(),
                reqDTO.getPurchaseOrderId(),
                reqDTO.getPurchaseOrderNo() != null ? reqDTO.getPurchaseOrderNo() : existingStockIn.getStockInInfo().getPurchaseOrderNo(),
                reqDTO.getWarehouseId(),
                reqDTO.getWarehouseName() != null ? reqDTO.getWarehouseName() : existingStockIn.getStockInInfo().getWarehouseName(),
                existingStockIn.getStockInInfo().getStatus(), // 保持原状态
                reqDTO.getTotalAmount(),
                reqDTO.getRemark()
        );
        existingStockIn.updateStockInInfo(newInfo);

        // 更新明细项
        List<com.erp.purchase.domain.entity.StockInItem> items =
                StockInConvert.INSTANCE.convertStockInItemList(reqDTO.getItems());
        existingStockIn.setItems(items);

        stockInRepository.update(existingStockIn);
    }

    /**
     * 删除采购入库单
     *
     * @param id 采购入库单ID
     * @throws BusinessException 当采购入库单不存在时抛出业务异常
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteStockIn(Long id) {
        StockIn stockIn = stockInRepository.findById(id);
        if (stockIn == null) {
            throw new BusinessException(PurchaseErrorCodeEnum.PARAMETER_ERROR.getCode(), "入库单不存在");
        }
        stockInRepository.deleteById(id);
    }

    /**
     * 根据ID查询采购入库单详情（含物料信息）
     *
     * @param id 采购入库单ID
     * @return 采购入库单响应DTO
     * @throws BusinessException 当采购入库单不存在时抛出业务异常
     */
    @Transactional(readOnly = true)
    public StockInRespDTO getStockInById(Long id) {
        StockIn stockIn = stockInRepository.findById(id);
        if (stockIn == null) {
            throw new BusinessException(PurchaseErrorCodeEnum.PARAMETER_ERROR.getCode(), "入库单不存在");
        }

        // 转换为DTO
        StockInRespDTO respDTO = StockInConvert.INSTANCE.stockInToDTO(stockIn);

        // 收集所有物料ID
        List<Long> materialIds = stockIn.getItems().stream()
                .map(item -> item.getStockInItemInfo().getMaterialId())
                .distinct()
                .toList();

        // 通过领域服务批量查询物料信息
        Map<Long, MaterialSupplierDomainService.MaterialInfo> materialMap =
                materialSupplierDomainService.batchQueryMaterials(materialIds);

        // 填充明细中的物料信息
        if (respDTO.getItems() != null && materialMap != null) {
            for (StockInItemRespDTO itemDTO : respDTO.getItems()) {
                MaterialSupplierDomainService.MaterialInfo material = materialMap.get(itemDTO.getMaterialId());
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
     * 查询所有采购入库单列表
     *
     * @return 采购入库单响应DTO列表
     */
    @Transactional(readOnly = true)
    public List<StockInRespDTO> getStockInList() {
        List<StockIn> stockIns = stockInRepository.findAll();
        return stockIns.stream()
                .map(StockInConvert.INSTANCE::stockInToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 根据采购订单ID查询采购入库单列表
     *
     * @param purchaseOrderId 采购订单ID
     * @return 采购入库单响应DTO列表
     */
    @Transactional(readOnly = true)
    public List<StockInRespDTO> getStockInsByPurchaseOrderId(Long purchaseOrderId) {
        List<StockIn> stockIns = stockInRepository.findByPurchaseOrderId(purchaseOrderId);
        return stockIns.stream()
                .map(StockInConvert.INSTANCE::stockInToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 根据供应商ID查询采购入库单列表
     *
     * @param supplierId 供应商ID
     * @return 采购入库单响应DTO列表
     */
    @Transactional(readOnly = true)
    public List<StockInRespDTO> getStockInsBySupplierId(Long supplierId) {
        List<StockIn> stockIns = stockInRepository.findBySupplierId(supplierId);
        return stockIns.stream()
                .map(StockInConvert.INSTANCE::stockInToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 根据状态查询采购入库单列表
     *
     * @param status 状态
     * @return 采购入库单响应DTO列表
     */
    @Transactional(readOnly = true)
    public List<StockInRespDTO> getStockInsByStatus(Integer status) {
        List<StockIn> stockIns = stockInRepository.findByStatus(status);
        return stockIns.stream()
                .map(StockInConvert.INSTANCE::stockInToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 根据仓库ID查询采购入库单列表
     *
     * @param warehouseId 仓库ID
     * @return 采购入库单响应DTO列表
     */
    @Transactional(readOnly = true)
    public List<StockInRespDTO> getStockInsByWarehouseId(Long warehouseId) {
        List<StockIn> stockIns = stockInRepository.findByWarehouseId(warehouseId);
        return stockIns.stream()
                .map(StockInConvert.INSTANCE::stockInToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 确认采购入库单
     *
     * @param id 采购入库单ID
     * @throws BusinessException 当采购入库单不存在时抛出业务异常
     */
    @Transactional(rollbackFor = Exception.class)
    public void confirmStockIn(Long id) {
        StockIn stockIn = stockInRepository.findById(id);
        if (stockIn == null) {
            throw new BusinessException(PurchaseErrorCodeEnum.PARAMETER_ERROR.getCode(), "入库单不存在");
        }
        stockIn.confirm();
        stockInRepository.update(stockIn);
    }

    /**
     * 完成采购入库单
     *
     * @param id 采购入库单ID
     * @throws BusinessException 当采购入库单不存在时抛出业务异常
     */
    @Transactional(rollbackFor = Exception.class)
    public void completeStockIn(Long id) {
        StockIn stockIn = stockInRepository.findById(id);
        if (stockIn == null) {
            throw new BusinessException(PurchaseErrorCodeEnum.PARAMETER_ERROR.getCode(), "入库单不存在");
        }
        stockIn.complete();
        stockInRepository.update(stockIn);
    }

    /**
     * 取消采购入库单
     *
     * @param id 采购入库单ID
     * @throws BusinessException 当采购入库单不存在时抛出业务异常
     */
    @Transactional(rollbackFor = Exception.class)
    public void cancelStockIn(Long id) {
        StockIn stockIn = stockInRepository.findById(id);
        if (stockIn == null) {
            throw new BusinessException(PurchaseErrorCodeEnum.PARAMETER_ERROR.getCode(), "入库单不存在");
        }
        stockIn.cancel();
        stockInRepository.update(stockIn);
    }

    /**
     * 分页查询采购入库单
     * 支持按入库单号（模糊）、供应商ID、采购订单ID、仓库ID、状态进行组合查询
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 采购入库单分页结果
     */
    @Transactional(readOnly = true)
    public PageResult<StockInItemDTO> pageQuery(StockInPageQueryReqDTO queryReqDTO) {
        // 调用仓储层进行分页查询，返回PO分页结果
        IPage<StockInPO> poPage = stockInRepository.pageQuery(queryReqDTO);

        // 使用MapStruct转换PO列表为ItemDTO列表
        List<StockInItemDTO> itemList = StockInPageConvert.INSTANCE.poListToItemDTOList(poPage.getRecords());

        return PageResult.of(
                poPage.getTotal(),
                poPage.getPages(),
                (int) poPage.getCurrent(),
                (int) poPage.getSize(),
                itemList
        );
    }
}
