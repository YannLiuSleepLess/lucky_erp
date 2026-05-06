package com.erp.sale.application.assembler;

import com.erp.sale.domain.dto.req.StockOutItemReqDTO;
import com.erp.sale.domain.dto.req.StockOutReqDTO;
import com.erp.sale.domain.dto.resp.StockOutItemRespDTO;
import com.erp.sale.domain.dto.resp.StockOutRespDTO;
import com.erp.sale.domain.entity.StockOut;
import com.erp.sale.domain.entity.StockOutItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 销售出库单对象转换器
 * <p>负责销售出库单相关对象之间的转换，包括DTO、Entity之间的相互转换</p>
 *
 * @author ERP Team
 */
@Mapper
public interface StockOutAssembler {
    /**
     * 获取单例实例
     */
    StockOutAssembler INSTANCE = Mappers.getMapper(StockOutAssembler.class);

    /**
     * 将销售出库单请求DTO转换为实体对象
     * <p>同时计算出库单总金额并构建值对象</p>
     *
     * @param reqDTO 销售出库单请求DTO
     * @return 销售出库单实体
     */
    @Mappings({
            @Mapping(target = "items", source = "items"),
            @Mapping(target = "stockOutInfo.stockOutNo", source = "stockOutNo"),
            @Mapping(target = "stockOutInfo.stockOutDate", source = "stockOutDate"),
            @Mapping(target = "stockOutInfo.customerId", source = "customerId"),
            @Mapping(target = "stockOutInfo.customerName", source = "customerName"),
            @Mapping(target = "stockOutInfo.saleOrderId", source = "saleOrderId"),
            @Mapping(target = "stockOutInfo.orderNo", source = "orderNo"),
            @Mapping(target = "stockOutInfo.warehouseId", source = "warehouseId"),
            @Mapping(target = "stockOutInfo.warehouseName", source = "warehouseName"),
            @Mapping(target = "stockOutInfo.status", ignore = true),
            @Mapping(target = "stockOutInfo.totalAmount", ignore = true),
            @Mapping(target = "stockOutInfo.remark", source = "remark")
    })
    StockOut stockOutDTOToEntityConvert(StockOutReqDTO reqDTO);

    /**
     * 将销售出库单实体转换为响应DTO
     *
     * @param stockOut 销售出库单实体
     * @return 销售出库单响应DTO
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
            @Mapping(target = "createTime", source = "createTime"),
            @Mapping(target = "items", source = "items")
    })
    StockOutRespDTO stockOutToDTO(StockOut stockOut);

    /**
     * 将销售出库单实体列表转换为响应DTO列表
     *
     * @param stockOuts 销售出库单实体列表
     * @return 销售出库单响应DTO列表
     */
    List<StockOutRespDTO> stockOutsToDTOs(List<StockOut> stockOuts);

    /**
     * 将出库项请求DTO转换为实体对象
     * <p>同时计算小计金额（数量*单价）</p>
     *
     * @param itemReqDTO 出库项请求DTO
     * @return 出库项实体
     */
    StockOutItem stockOutItemDTOToEntityConvert(StockOutItemReqDTO itemReqDTO);

    /**
     * 将出库项实体转换为响应DTO
     *
     * @param item 出库项实体
     * @return 出库项响应DTO
     */
    StockOutItemRespDTO stockOutItemToDTO(StockOutItem item);


}
