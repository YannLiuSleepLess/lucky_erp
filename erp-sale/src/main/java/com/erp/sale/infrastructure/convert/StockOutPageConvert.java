package com.erp.sale.infrastructure.convert;

import com.erp.sale.domain.dto.resp.StockOutItemDTO;
import com.erp.sale.domain.entity.StockOut;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 销售出库分页查询对象转换器
 * <p>负责销售出库Entity到分页响应Item DTO的转换</p>
 *
 * @author ERP Team
 */
@Mapper
public interface StockOutPageConvert {
    /**
     * 获取单例实例
     */
    StockOutPageConvert INSTANCE = Mappers.getMapper(StockOutPageConvert.class);

    /**
     * 将销售出库实体转换为分页响应项DTO
     *
     * @param stockOut 销售出库实体
     * @return 销售出库分页响应项DTO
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
            @Mapping(target = "remark", source = "stockOutInfo.remark"),
            @Mapping(target = "createTime", source = "createTime")
    })
    StockOutItemDTO stockOutToItemDTO(StockOut stockOut);

    /**
     * 将销售出库实体列表转换为分页响应项DTO列表
     *
     * @param stockOuts 销售出库实体列表
     * @return 销售出库分页响应项DTO列表
     */
    List<StockOutItemDTO> stockOutListToItemDTOList(List<StockOut> stockOuts);
}
