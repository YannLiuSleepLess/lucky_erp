package com.erp.sale.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import com.erp.common.tenant.TenantContextHolder;
import com.erp.sale.application.assembler.StockOutAssembler;
import com.erp.sale.constant.StockOutStatusConstant;
import com.erp.sale.domain.dto.MaterialInfoDTO;
import com.erp.sale.domain.dto.req.StockOutPageQueryReqDTO;
import com.erp.sale.domain.dto.req.StockOutReqDTO;
import com.erp.sale.domain.dto.resp.StockOutItemDTO;
import com.erp.sale.domain.dto.resp.StockOutItemRespDTO;
import com.erp.sale.domain.dto.resp.StockOutRespDTO;
import com.erp.sale.domain.entity.StockOut;
import com.erp.sale.domain.entity.valueobject.StockOutInfo;
import com.erp.sale.domain.repository.BasicDataRepository;
import com.erp.sale.domain.repository.StockOutRepository;
import com.erp.sale.exception.SaleErrorCodeEnum;
import com.erp.sale.infrastructure.convert.StockOutPageConvert;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 销售出库单应用服务
 * <p>负责销售出库单的业务流程编排</p>
 *
 * @author ERP Team
 */
@Service
@RequiredArgsConstructor
public class StockOutAppService {

    private final StockOutRepository stockOutRepository;
    private final BasicDataRepository basicDataRepository;

    /**
     * 创建销售出库单
     *
     * @param reqDTO 销售出库单请求DTO
     * @return 销售出库单响应DTO
     */
    @Transactional(rollbackFor = Exception.class)
    public StockOutRespDTO createStockOut(StockOutReqDTO reqDTO) {
        StockOut stockOut = StockOutAssembler.INSTANCE.stockOutDTOToEntityConvert(reqDTO);
        stockOut.setTenantId(TenantContextHolder.getTenantId());

        // 业务逻辑：计算出库项的小计金额和总金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        if (stockOut.getItems() != null) {
            for (var item : stockOut.getItems()) {
                if (item.getStockOutQuantity() != null && item.getUnitPrice() != null) {
                    BigDecimal subtotal = item.getStockOutQuantity().multiply(item.getUnitPrice());
                    item.setSubtotal(subtotal);
                    totalAmount = totalAmount.add(subtotal);
                }
            }
        }

        // 业务逻辑：设置初始状态和总金额
        var stockOutInfo = stockOut.getStockOutInfo();
        if (stockOutInfo != null) {
            var updatedInfo = StockOutInfo.builder()
                    .stockOutNo(stockOutInfo.getStockOutNo())
                    .stockOutDate(stockOutInfo.getStockOutDate())
                    .customerId(stockOutInfo.getCustomerId())
                    .customerName(stockOutInfo.getCustomerName())
                    .saleOrderId(stockOutInfo.getSaleOrderId())
                    .orderNo(stockOutInfo.getOrderNo())
                    .warehouseId(stockOutInfo.getWarehouseId())
                    .warehouseName(stockOutInfo.getWarehouseName())
                    .status(StockOutStatusConstant.STATUS_PENDING)  // 设置初始状态
                    .totalAmount(totalAmount)  // 设置总金额
                    .remark(stockOutInfo.getRemark())
                    .build();
            stockOut.setStockOutInfo(updatedInfo);
        }

        StockOut savedStockOut = stockOutRepository.save(stockOut);
        return StockOutAssembler.INSTANCE.stockOutToDTO(savedStockOut);
    }

    /**
     * 根据ID查询销售出库单
     *
     * @param id 出库单ID
     * @return 销售出库单响应DTO
     */
    public StockOutRespDTO getStockOutById(Long id) {
        StockOut stockOut = stockOutRepository.findById(id);
        if (stockOut == null) {
            return null;
        }

        StockOutRespDTO respDTO = StockOutAssembler.INSTANCE.stockOutToDTO(stockOut);

        // 通过Feign调用获取物料基础信息并回填到明细中
        fillMaterialInfo(respDTO);

        return respDTO;
    }

    /**
     * 回填物料基础信息到出库单明细
     * <p>只补充物料名称、规格、单位，不覆盖已有字段</p>
     *
     * @param respDTO 销售出库单响应DTO
     */
    private void fillMaterialInfo(StockOutRespDTO respDTO) {
        if (respDTO == null || respDTO.getItems() == null || respDTO.getItems().isEmpty()) {
            return;
        }

        // 收集所有物料ID
        List<Long> materialIds = respDTO.getItems().stream()
                .map(StockOutItemRespDTO::getMaterialId)
                .filter(materialId -> materialId != null)
                .distinct()
                .collect(Collectors.toList());

        if (materialIds.isEmpty()) {
            return;
        }

        // 批量查询物料信息
        Map<String, MaterialInfoDTO> materialInfoMap = basicDataRepository.batchQueryMaterials(materialIds);

        if (materialInfoMap == null || materialInfoMap.isEmpty()) {
            return;
        }

        // 回填物料信息到每个明细项
        for (StockOutItemRespDTO item : respDTO.getItems()) {
            if (item.getMaterialId() != null) {
                String materialIdKey = String.valueOf(item.getMaterialId());
                MaterialInfoDTO materialInfo = materialInfoMap.get(materialIdKey);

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

    /**
     * 根据客户ID查询销售出库单列表
     *
     * @param customerId 客户ID
     * @return 销售出库单响应DTO列表
     */
    public List<StockOutRespDTO> getStockOutsByCustomerId(Long customerId) {
        List<StockOut> stockOuts = stockOutRepository.findByCustomerId(customerId);
        return StockOutAssembler.INSTANCE.stockOutsToDTOs(stockOuts);
    }

    /**
     * 根据销售订单ID查询销售出库单列表
     *
     * @param saleOrderId 销售订单ID
     * @return 销售出库单响应DTO列表
     */
    public List<StockOutRespDTO> getStockOutsBySaleOrderId(Long saleOrderId) {
        List<StockOut> stockOuts = stockOutRepository.findBySaleOrderId(saleOrderId);
        return StockOutAssembler.INSTANCE.stockOutsToDTOs(stockOuts);
    }

    /**
     * 根据状态查询销售出库单列表
     *
     * @param status 出库单状态
     * @return 销售出库单响应DTO列表
     */
    public List<StockOutRespDTO> getStockOutsByStatus(Integer status) {
        List<StockOut> stockOuts = stockOutRepository.findByStatus(status);
        return StockOutAssembler.INSTANCE.stockOutsToDTOs(stockOuts);
    }

    /**
     * 更新销售出库单
     *
     * @param reqDTO 销售出库单请求DTO
     * @return 销售出库单响应DTO
     */
    @Transactional(rollbackFor = Exception.class)
    public StockOutRespDTO updateStockOut(StockOutReqDTO reqDTO) {
        // 验证ID是否存在
        if (reqDTO.getId() == null) {
            throw new BusinessException(SaleErrorCodeEnum.STOCK_OUT_ID_REQUIRED);
        }

        // 验证出库单是否存在
        StockOut existingStockOut = stockOutRepository.findById(reqDTO.getId());
        if (existingStockOut == null) {
            throw new BusinessException(SaleErrorCodeEnum.STOCK_OUT_NOT_FOUND);
        }

        // 检查出库单状态，只有待出库状态的出库单才能被修改
        Integer currentStatus = existingStockOut.getStockOutInfo().getStatus();
        if (currentStatus != StockOutStatusConstant.STATUS_PENDING) {
            throw new BusinessException(SaleErrorCodeEnum.STOCK_OUT_STATUS_INVALID_FOR_UPDATE);
        }

        StockOut stockOut = StockOutAssembler.INSTANCE.stockOutDTOToEntityConvert(reqDTO);
        // 保持原有状态不变
        var originalInfo = stockOut.getStockOutInfo();
        var updatedStockOutInfo = StockOutInfo.builder()
                .stockOutNo(originalInfo.getStockOutNo())
                .stockOutDate(originalInfo.getStockOutDate())
                .customerId(originalInfo.getCustomerId())
                .customerName(originalInfo.getCustomerName())
                .saleOrderId(originalInfo.getSaleOrderId())
                .orderNo(originalInfo.getOrderNo())
                .warehouseId(originalInfo.getWarehouseId())
                .warehouseName(originalInfo.getWarehouseName())
                .status(currentStatus) // 保持原状态
                .totalAmount(originalInfo.getTotalAmount())
                .remark(originalInfo.getRemark())
                .build();
        stockOut.setTenantId(TenantContextHolder.getTenantId());
        // 设置更新后的值对象
        stockOut.setStockOutInfo(updatedStockOutInfo);

        StockOut updatedStockOut = stockOutRepository.save(stockOut);
        return StockOutAssembler.INSTANCE.stockOutToDTO(updatedStockOut);
    }

    /**
     * 删除销售出库单
     *
     * @param id 出库单ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteStockOut(Long id) {
        stockOutRepository.deleteById(id);
    }

    /**
     * 分页查询销售出库单
     * <p>支持按出库单编号（模糊）、客户ID、销售订单ID、仓库ID、状态进行组合查询</p>
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 销售出库单分页结果
     */
    @Transactional(readOnly = true)
    public PageResult<StockOutItemDTO> pageQuery(StockOutPageQueryReqDTO queryReqDTO) {
        // 调用仓储层进行分页查询
        IPage<StockOut> stockOutPage = stockOutRepository.pageQuery(queryReqDTO);

        // 使用MapStruct转换销售出库列表
        List<StockOutItemDTO> itemList = StockOutPageConvert.INSTANCE.stockOutListToItemDTOList(stockOutPage.getRecords());

        return PageResult.of(
                stockOutPage.getTotal(),
                stockOutPage.getPages(),
                (int) stockOutPage.getCurrent(),
                (int) stockOutPage.getSize(),
                itemList
        );
    }

    /**
     * 根据销售订单ID更新销售出库单状态
     *
     * @param saleOrderId 销售订单ID
     * @param status      新状态
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateStockOutStatusBySaleOrderId(Long saleOrderId, Integer status) {
        stockOutRepository.updateStatusBySaleOrderId(saleOrderId, status);
    }

    /**
     * 根据销售订单ID更新销售出库单状态和出库时间
     *
     * @param saleOrderId  销售订单ID
     * @param status       新状态
     * @param outboundTime 出库时间
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateStockOutStatusBySaleOrderId(Long saleOrderId, Integer status, LocalDateTime outboundTime) {
        stockOutRepository.updateStatusAndOutboundTimeBySaleOrderId(saleOrderId, status, outboundTime);
    }
}
