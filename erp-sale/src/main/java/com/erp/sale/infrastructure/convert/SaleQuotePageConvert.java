package com.erp.sale.infrastructure.convert;

import com.erp.sale.domain.dto.resp.SaleQuoteItemDTO;
import com.erp.sale.domain.entity.SaleQuote;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 销售报价分页查询对象转换器
 * <p>负责销售报价Entity到分页响应Item DTO的转换</p>
 *
 * @author ERP Team
 */
@Mapper
public interface SaleQuotePageConvert {
    /**
     * 获取单例实例
     */
    SaleQuotePageConvert INSTANCE = Mappers.getMapper(SaleQuotePageConvert.class);

    /**
     * 将销售报价实体转换为分页响应项DTO
     *
     * @param saleQuote 销售报价实体
     * @return 销售报价分页响应项DTO
     */
    @Mappings({
            @Mapping(target = "quoteNo", source = "quoteInfo.quoteNo"),
            @Mapping(target = "quoteDate", source = "quoteInfo.quoteDate"),
            @Mapping(target = "customerId", source = "quoteInfo.customerId"),
            @Mapping(target = "customerName", source = "quoteInfo.customerName"),
            @Mapping(target = "status", source = "quoteInfo.status"),
            @Mapping(target = "validityPeriod", source = "quoteInfo.validityPeriod"),
            @Mapping(target = "remark", source = "quoteInfo.remark")
    })
    SaleQuoteItemDTO saleQuoteToItemDTO(SaleQuote saleQuote);

    /**
     * 将销售报价实体列表转换为分页响应项DTO列表
     *
     * @param saleQuotes 销售报价实体列表
     * @return 销售报价分页响应项DTO列表
     */
    List<SaleQuoteItemDTO> saleQuoteListToItemDTOList(List<SaleQuote> saleQuotes);
}
