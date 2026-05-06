package com.erp.purchase.infrastructure.convert;

import com.erp.purchase.domain.entity.StockIn;
import com.erp.purchase.domain.entity.StockInItem;
import com.erp.purchase.infrastructure.po.StockInItemPO;
import com.erp.purchase.infrastructure.po.StockInPO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 采购入库单PO与Entity转换器
 * <p>基于MapStruct实现PO与领域实体之间的转换</p>
 *
 * @author ERP Team
 */
@Mapper
public interface StockInPoConvert {
    StockInPoConvert INSTANCE = Mappers.getMapper(StockInPoConvert.class);

    /**
     * PO转Entity（不含明细）
     *
     * @param stockInPO 采购入库单PO
     * @return 采购入库单实体
     */
    @Mappings({
            @Mapping(target = "items", ignore = true),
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
            @Mapping(target = "stockInInfo.remark", source = "remark")
    })
    StockIn stockInPOToEntity(StockInPO stockInPO);

    /**
     * PO转Entity（含明细）
     *
     * @param stockInPO      采购入库单PO
     * @param stockInItemPOs 采购入库单明细PO列表
     * @return 采购入库单实体
     */
    @Mappings({
            @Mapping(target = "items", source = "items")
    })
    default StockIn stockInPOToEntity(StockInPO stockInPO, List<StockInItemPO> stockInItemPOs) {
        StockIn stockIn = stockInPOToEntity(stockInPO);
        if (stockInItemPOs != null && !stockInItemPOs.isEmpty()) {
            stockIn.setItems(stockInItemPOsToEntities(stockInItemPOs));
        }
        return stockIn;
    }

    /**
     * Entity转PO
     *
     * @param stockIn 采购入库单实体
     * @return 采购入库单PO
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
            @Mapping(target = "remark", source = "stockInInfo.remark")
    })
    StockInPO stockInToPO(StockIn stockIn);

    /**
     * Entity明细列表转PO列表
     *
     * @param items 采购入库单明细列表
     * @return 采购入库单明细PO列表
     */
    @Mappings({
            @Mapping(target = "stockInId", source = "stockIn.id")
    })
    List<StockInItemPO> stockInItemsToPOs(List<StockInItem> items);

    /**
     * Entity明细列表转PO列表（便捷方法）
     *
     * @param stockIn 采购入库单实体
     * @return 采购入库单明细PO列表
     */
    default List<StockInItemPO> stockInItemsToPOs(StockIn stockIn) {
        if (stockIn == null || stockIn.getItems() == null) {
            return null;
        }
        return stockInItemsToPOs(stockIn.getItems());
    }

    /**
     * PO明细转Entity明细
     *
     * @param stockInItemPO 采购入库单明细PO
     * @return 采购入库单明细实体
     */
    @Mappings({
            @Mapping(target = "stockInItemInfo.materialId", source = "materialId"),
            @Mapping(target = "stockInItemInfo.stockInQuantity", source = "stockInQuantity"),
            @Mapping(target = "stockInItemInfo.unitPrice", source = "unitPrice"),
            @Mapping(target = "stockInItemInfo.subtotal", source = "subtotal"),
            @Mapping(target = "stockInItemInfo.batchNo", source = "batchNo")
    })
    StockInItem stockInItemPOToEntity(StockInItemPO stockInItemPO);

    /**
     * PO明细列表转Entity明细列表
     *
     * @param stockInItemPOs 采购入库单明细PO列表
     * @return 采购入库单明细实体列表
     */
    List<StockInItem> stockInItemPOsToEntities(List<StockInItemPO> stockInItemPOs);

    /**
     * Entity明细转PO明细
     *
     * @param stockInItem 采购入库单明细实体
     * @return 采购入库单明细PO
     */
    @Mappings({
            @Mapping(target = "materialId", source = "stockInItemInfo.materialId"),
            @Mapping(target = "stockInQuantity", source = "stockInItemInfo.stockInQuantity"),
            @Mapping(target = "unitPrice", source = "stockInItemInfo.unitPrice"),
            @Mapping(target = "subtotal", source = "stockInItemInfo.subtotal"),
            @Mapping(target = "batchNo", source = "stockInItemInfo.batchNo")
    })
    StockInItemPO stockInItemToPO(StockInItem stockInItem);
}
