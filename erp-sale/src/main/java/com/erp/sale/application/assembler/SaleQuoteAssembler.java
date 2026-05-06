package com.erp.sale.application.assembler;

import com.erp.sale.domain.dto.req.SaleQuoteReqDTO;
import com.erp.sale.domain.dto.resp.SaleQuoteItemRespDTO;
import com.erp.sale.domain.dto.resp.SaleQuoteRespDTO;
import com.erp.sale.domain.entity.SaleQuote;
import com.erp.sale.domain.entity.SaleQuoteItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 销售报价对象转换器
 * <p>负责销售报价相关对象之间的转换，包括DTO、Entity之间的相互转换</p>
 *
 * @author ERP Team
 */
@Mapper
public interface SaleQuoteAssembler {
    /**
     * 获取单例实例
     */
    SaleQuoteAssembler INSTANCE = Mappers.getMapper(SaleQuoteAssembler.class);

    /**
     * 将销售报价请求DTO转换为实体对象
     *
     * @param reqDTO 销售报价请求DTO
     * @return 销售报价实体
     */
    @Mappings({
            @Mapping(target = "items", source = "items"),
            @Mapping(target = "quoteInfo.quoteNo", source = "quoteNo"),
            @Mapping(target = "quoteInfo.quoteDate", source = "quoteDate"),
            @Mapping(target = "quoteInfo.customerId", source = "customerId"),
            @Mapping(target = "quoteInfo.customerName", source = "customerName"),
            @Mapping(target = "quoteInfo.status", ignore = true),
            @Mapping(target = "quoteInfo.validityPeriod", source = "validityPeriod"),
            @Mapping(target = "quoteInfo.remark", source = "remark")
    })
    SaleQuote quoteDTOToEntityConvert(SaleQuoteReqDTO reqDTO);


    /**
     * 将销售报价实体转换为响应DTO
     *
     * @param saleQuote 销售报价实体
     * @return 销售报价响应DTO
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
    SaleQuoteRespDTO quoteToDTO(SaleQuote saleQuote);


    /**
     * 将销售报价实体列表转换为响应DTO列表
     *
     * @param saleQuotes 销售报价实体列表
     * @return 销售报价响应DTO列表
     */
    List<SaleQuoteRespDTO> quotesToDTOs(List<SaleQuote> saleQuotes);


    /**
     * 将报价项实体转换为响应DTO
     *
     * @param item 报价项实体
     * @return 报价项响应DTO
     */
    SaleQuoteItemRespDTO quoteItemToDTO(SaleQuoteItem item);


}
