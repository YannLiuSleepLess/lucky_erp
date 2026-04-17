package com.erp.purchase.application.assembler;

import com.erp.purchase.application.dto.StockInItemReqDTO;
import com.erp.purchase.application.dto.StockInItemRespDTO;
import com.erp.purchase.application.dto.StockInReqDTO;
import com.erp.purchase.application.dto.StockInRespDTO;
import com.erp.purchase.domain.entity.StockIn;
import com.erp.purchase.domain.entity.StockInItem;
import com.erp.purchase.domain.entity.valueobject.StockInInfo;
import com.erp.purchase.domain.entity.valueobject.StockInItemInfo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 采购入库单对象转换器
 * <p>基于MapStruct实现DTO、Entity之间的对象转换</p>
 *
 * @author ERP Team
 */
@Mapper(componentModel = "spring")
public interface StockInConvert {
    StockInConvert INSTANCE = Mappers.getMapper(StockInConvert.class);

    /**
     * 将采购入库单请求DTO转换为实体对象
     *
     * @param stockInReqDTO 采购入库单请求DTO
     * @return 采购入库单实体对象
     */
    @Mappings({
            @Mapping(target = "tenantId", ignore = true),
            @Mapping(target = "stockInInfo", expression = "java(buildStockInInfo(stockInReqDTO))"),
            @Mapping(target = "items", expression = "java(convertStockInItemList(stockInReqDTO.getItems()))")
    })
    StockIn stockInReqDTOToEntityConvert(StockInReqDTO stockInReqDTO);

    /**
     * 将采购入库单实体对象转换为响应DTO
     *
     * @param stockIn 采购入库单实体对象
     * @return 采购入库单响应DTO
     */
    @Mappings({
            @Mapping(target = "stockInNo", source = "stockInInfo.stockInNo"),
            @Mapping(target = "stockInDate", source = "stockInInfo.stockInDate"),
            @Mapping(target = "supplierId", source = "stockInInfo.supplierId"),
            @Mapping(target = "supplierName", source = "stockInInfo.supplierName"),
            @Mapping(target = "purchaseOrderId", source = "stockInInfo.purchaseOrderId"),
            @Mapping(target = "purchaseOrderNo", source = "stockInInfo.purchaseOrderNo"),
            @Mapping(target = "warehouseId", source = "stockInInfo.warehouseId"),
            @Mapping(target = "warehouseName", source = "stockInInfo.warehouseName"),
            @Mapping(target = "status", source = "stockInInfo.status"),
            @Mapping(target = "totalAmount", source = "stockInInfo.totalAmount"),
            @Mapping(target = "remark", source = "stockInInfo.remark"),
            @Mapping(target = "items", expression = "java(convertStockInItemRespList(stockIn.getItems()))")
    })
    StockInRespDTO stockInToDTO(StockIn stockIn);

    /**
     * 构建入库单信息值对象
     *
     * @param dto 采购入库单请求DTO
     * @return 入库单信息值对象
     */
    default StockInInfo buildStockInInfo(StockInReqDTO dto) {
        if (dto == null) {
            return null;
        }
        return new StockInInfo(
                dto.getStockInNo(),
                dto.getStockInDate(),
                dto.getSupplierId(),
                dto.getSupplierName(),
                dto.getPurchaseOrderId(),
                dto.getPurchaseOrderNo(),
                dto.getWarehouseId(),
                dto.getWarehouseName(),
                dto.getStatus(),
                dto.getTotalAmount(),
                dto.getRemark()
        );
    }

    /**
     * 转换入库明细列表
     *
     * @param itemDTOs 入库明细请求DTO列表
     * @return 入库明细实体列表
     */
    default List<StockInItem> convertStockInItemList(List<StockInItemReqDTO> itemDTOs) {
        if (itemDTOs == null) {
            return new ArrayList<>();
        }
        List<StockInItem> items = new ArrayList<>();
        for (StockInItemReqDTO itemDTO : itemDTOs) {
            items.add(stockInItemReqDTOToEntity(itemDTO));
        }
        return items;
    }

    /**
     * 将入库明细请求DTO转换为实体对象
     *
     * @param itemDTO 入库明细请求DTO
     * @return 入库明细实体对象
     */
    @Mappings({
            @Mapping(target = "stockInId", source = "stockInId"),
            @Mapping(target = "stockInItemInfo", expression = "java(buildStockInItemInfo(itemDTO))")
    })
    StockInItem stockInItemReqDTOToEntity(StockInItemReqDTO itemDTO);

    /**
     * 构建入库明细信息值对象
     *
     * @param dto 入库明细请求DTO
     * @return 入库明细信息值对象
     */
    default StockInItemInfo buildStockInItemInfo(StockInItemReqDTO dto) {
        if (dto == null) {
            return null;
        }
        BigDecimal subtotal = dto.getSubtotal();
        if (subtotal == null && dto.getStockInQuantity() != null && dto.getUnitPrice() != null) {
            subtotal = dto.getUnitPrice().multiply(dto.getStockInQuantity());
        }
        return new StockInItemInfo(
                dto.getMaterialId(),
                dto.getStockInQuantity(),
                dto.getUnitPrice(),
                subtotal,
                dto.getBatchNo()
        );
    }

    /**
     * 转换入库明细实体列表为响应DTO列表
     *
     * @param items 入库明细实体列表
     * @return 入库明细响应DTO列表
     */
    default List<StockInItemRespDTO> convertStockInItemRespList(List<StockInItem> items) {
        if (items == null) {
            return new ArrayList<>();
        }
        List<StockInItemRespDTO> itemDTOs = new ArrayList<>();
        for (StockInItem item : items) {
            itemDTOs.add(stockInItemToRespDTO(item));
        }
        return itemDTOs;
    }

    /**
     * 将入库明细实体对象转换为响应DTO
     *
     * @param item 入库明细实体对象
     * @return 入库明细响应DTO
     */
    @Mappings({
            @Mapping(target = "stockInId", source = "stockInId"),
            @Mapping(target = "materialId", source = "stockInItemInfo.materialId"),
            @Mapping(target = "stockInQuantity", source = "stockInItemInfo.stockInQuantity"),
            @Mapping(target = "unitPrice", source = "stockInItemInfo.unitPrice"),
            @Mapping(target = "subtotal", source = "stockInItemInfo.subtotal"),
            @Mapping(target = "batchNo", source = "stockInItemInfo.batchNo")
    })
    StockInItemRespDTO stockInItemToRespDTO(StockInItem item);
}
