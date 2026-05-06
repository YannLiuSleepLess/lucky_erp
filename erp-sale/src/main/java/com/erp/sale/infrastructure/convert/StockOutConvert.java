package com.erp.sale.infrastructure.convert;

import com.erp.sale.domain.entity.StockOut;
import com.erp.sale.domain.entity.StockOutItem;
import com.erp.sale.domain.entity.valueobject.StockOutInfo;
import com.erp.sale.infrastructure.po.StockOutItemPO;
import com.erp.sale.infrastructure.po.StockOutPO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 销售出库单对象转换器（基础设施层）
 * <p>负责销售出库单Entity与PO之间的转换，用于持久化层数据映射</p>
 *
 * @author ERP Team
 */
@Mapper
public interface StockOutConvert {
    /**
     * 获取单例实例
     */
    StockOutConvert INSTANCE = Mappers.getMapper(StockOutConvert.class);

    /**
     * 将销售出库单PO转换为实体对象（不包含明细项）
     *
     * @param stockOutPO 销售出库单PO
     * @return 销售出库单实体
     */
    @Mappings({
            @Mapping(target = "items", ignore = true),
            @Mapping(target = "stockOutInfo.stockOutNo", source = "stockOutNo"),
            @Mapping(target = "stockOutInfo.stockOutDate", source = "stockOutDate"),
            @Mapping(target = "stockOutInfo.customerId", source = "customerId"),
            @Mapping(target = "stockOutInfo.customerName", source = "customerName"),
            @Mapping(target = "stockOutInfo.saleOrderId", source = "saleOrderId"),
            @Mapping(target = "stockOutInfo.orderNo", source = "orderNo"),
            @Mapping(target = "stockOutInfo.warehouseId", source = "warehouseId"),
            @Mapping(target = "stockOutInfo.warehouseName", source = "warehouseName"),
            @Mapping(target = "stockOutInfo.status", source = "status"),
            @Mapping(target = "stockOutInfo.totalAmount", source = "totalAmount"),
            @Mapping(target = "stockOutInfo.remark", source = "remark")
    })
    StockOut stockOutPOToEntity(StockOutPO stockOutPO);

    /**
     * 将销售出库单PO和明细项PO列表转换为实体对象（包含明细项）
     *
     * @param stockOutPO      销售出库单PO
     * @param stockOutItemPOs 出库项PO列表
     * @return 销售出库单实体
     */
    default StockOut stockOutPOToEntity(StockOutPO stockOutPO, List<StockOutItemPO> stockOutItemPOs) {
        StockOut stockOut = stockOutPOToEntity(stockOutPO);
        if (stockOutItemPOs != null && !stockOutItemPOs.isEmpty()) {
            stockOut.setItems(stockOutItemPOsToEntities(stockOutItemPOs));
        }
        return stockOut;
    }

    /**
     * 将销售出库单实体转换为PO
     *
     * @param stockOut 销售出库单实体
     * @return 销售出库单PO
     */
    @Mappings({
            @Mapping(target = "stockOutNo", source = "stockOutInfo.stockOutNo"),
            @Mapping(target = "stockOutDate", source = "stockOutInfo.stockOutDate"),
            @Mapping(target = "customerId", source = "stockOutInfo.customerId"),
            @Mapping(target = "customerName", source = "stockOutInfo.customerName"),
            @Mapping(target = "saleOrderId", source = "stockOutInfo.saleOrderId"),
            @Mapping(target = "orderNo", source = "stockOutInfo.orderNo"),
            @Mapping(target = "warehouseId", source = "stockOutInfo.warehouseId"),
            @Mapping(target = "warehouseName", source = "stockOutInfo.warehouseName"),
            @Mapping(target = "status", source = "stockOutInfo.status"),
            @Mapping(target = "totalAmount", source = "stockOutInfo.totalAmount"),
            @Mapping(target = "remark", source = "stockOutInfo.remark")
    })
    StockOutPO stockOutToPO(StockOut stockOut);

    /**
     * 将出库项实体列表转换为PO列表
     * <p>同时设置出库项的外键（销售出库单ID）</p>
     *
     * @param items 出库项实体列表
     * @return 出库项PO列表
     */
    @Mappings({
            @Mapping(target = "stockOutId", source = "stockOut.id")
    })
    List<StockOutItemPO> stockOutItemsToPOs(List<StockOutItem> items);

    /**
     * 将销售出库单实体中的出库项转换为PO列表
     *
     * @param stockOut 销售出库单实体
     * @return 出库项PO列表
     */
    default List<StockOutItemPO> stockOutItemsToPOs(StockOut stockOut) {
        if (stockOut == null || stockOut.getItems() == null) {
            return null;
        }
        return stockOutItemsToPOs(stockOut.getItems());
    }

    /**
     * 将出库项PO转换为实体对象
     *
     * @param stockOutItemPO 出库项PO
     * @return 出库项实体
     */
    StockOutItem stockOutItemPOToEntity(StockOutItemPO stockOutItemPO);

    /**
     * 将出库项PO列表转换为实体列表
     *
     * @param stockOutItemPOs 出库项PO列表
     * @return 出库项实体列表
     */
    List<StockOutItem> stockOutItemPOsToEntities(List<StockOutItemPO> stockOutItemPOs);

    /**
     * 将出库项实体转换为PO
     *
     * @param stockOutItem 出库项实体
     * @return 出库项PO
     */
    StockOutItemPO stockOutItemToPO(StockOutItem stockOutItem);

    /**
     * 将PO映射为StockOutInfo值对象
     *
     * @param stockOutPO 销售出库单PO
     * @return StockOutInfo值对象
     */
    default StockOutInfo mapToStockOutInfo(StockOutPO stockOutPO) {
        if (stockOutPO == null) {
            return null;
        }
        return new StockOutInfo(
                stockOutPO.getStockOutNo(),
                stockOutPO.getStockOutDate(),
                stockOutPO.getCustomerId(),
                stockOutPO.getCustomerName(),
                stockOutPO.getSaleOrderId(),
                stockOutPO.getOrderNo(),
                stockOutPO.getWarehouseId(),
                stockOutPO.getWarehouseName(),
                stockOutPO.getStatus(),
                stockOutPO.getTotalAmount(),
                stockOutPO.getRemark()
        );
    }
}
