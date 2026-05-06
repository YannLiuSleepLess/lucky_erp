package com.erp.purchase.application.assembler;

import com.erp.purchase.domain.dto.StockInItemReqDTO;
import com.erp.purchase.domain.dto.StockInItemRespDTO;
import com.erp.purchase.domain.dto.StockInReqDTO;
import com.erp.purchase.domain.dto.StockInRespDTO;
import com.erp.purchase.domain.entity.StockIn;
import com.erp.purchase.domain.entity.StockInItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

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
            @Mapping(target = "stockInInfo.stockInNo", source = "stockInNo"),
            @Mapping(target = "stockInInfo.stockInDate", source = "stockInDate"),
            @Mapping(target = "stockInInfo.supplierId", source = "supplierId"),
            @Mapping(target = "stockInInfo.supplierName", source = "supplierName"),
            @Mapping(target = "stockInInfo.purchaseOrderId", source = "purchaseOrderId"),
            @Mapping(target = "stockInInfo.purchaseOrderNo", source = "purchaseOrderNo"),
            @Mapping(target = "stockInInfo.warehouseId", source = "warehouseId"),
            @Mapping(target = "stockInInfo.warehouseName", source = "warehouseName"),
            @Mapping(target = "stockInInfo.status", source = "status"),
            @Mapping(target = "stockInInfo.totalAmount", source = "totalAmount"),
            @Mapping(target = "stockInInfo.remark", source = "remark"),
            @Mapping(target = "items", source = "items")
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
            @Mapping(target = "createTime", source = "createTime")
    })
    StockInRespDTO stockInToDTO(StockIn stockIn);


    /**
     * 将入库明细请求DTO转换为实体对象
     *
     * @param itemDTO 入库明细请求DTO
     * @return 入库明细实体对象
     */
    @Mappings({
            @Mapping(target = "stockInId", source = "stockInId"),
            @Mapping(target = "stockInItemInfo.materialId", source = "materialId"),
            @Mapping(target = "stockInItemInfo.stockInQuantity", source = "stockInQuantity"),
            @Mapping(target = "stockInItemInfo.unitPrice", source = "unitPrice"),
            @Mapping(target = "stockInItemInfo.subtotal", source = "subtotal"),
            @Mapping(target = "stockInItemInfo.batchNo", source = "batchNo")
    })
    StockInItem stockInItemReqDTOToEntity(StockInItemReqDTO itemDTO);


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
