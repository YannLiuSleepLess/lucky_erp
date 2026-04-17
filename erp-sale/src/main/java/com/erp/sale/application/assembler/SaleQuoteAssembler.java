package com.erp.sale.application.assembler;

import com.erp.sale.application.dto.req.SaleQuoteItemReqDTO;
import com.erp.sale.application.dto.req.SaleQuoteReqDTO;
import com.erp.sale.application.dto.resp.SaleQuoteItemRespDTO;
import com.erp.sale.application.dto.resp.SaleQuoteRespDTO;
import com.erp.sale.domain.entity.SaleQuote;
import com.erp.sale.domain.entity.SaleQuoteItem;
import com.erp.sale.domain.entity.valueobject.SaleQuoteInfo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;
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
            @Mapping(target = "quoteInfo", expression = "java(mapToSaleQuoteInfo(reqDTO))")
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
            @Mapping(target = "validityPeriod", source = "quoteInfo.validityPeriod"),
            @Mapping(target = "remark", source = "quoteInfo.remark"),
            @Mapping(target = "items", source = "items")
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
     * 将报价项请求DTO转换为实体对象
     * <p>同时计算小计金额（数量*报价）</p>
     *
     * @param itemReqDTO 报价项请求DTO
     * @return 报价项实体
     */
    @Mappings({
            @Mapping(target = "subtotal", expression = "java(itemReqDTO.getQuantity().multiply(itemReqDTO.getQuoteUnitPrice()))")
    })
    SaleQuoteItem quoteItemDTOToEntityConvert(SaleQuoteItemReqDTO itemReqDTO);

    /**
     * 将报价项实体转换为响应DTO
     *
     * @param item 报价项实体
     * @return 报价项响应DTO
     */
    SaleQuoteItemRespDTO quoteItemToDTO(SaleQuoteItem item);

    /**
     * 将请求DTO映射为SaleQuoteInfo值对象
     *
     * @param reqDTO 销售报价请求DTO
     * @return SaleQuoteInfo值对象
     */
    default SaleQuoteInfo mapToSaleQuoteInfo(SaleQuoteReqDTO reqDTO) {
        if (reqDTO == null) {
            return null;
        }
        return new SaleQuoteInfo(
                reqDTO.getQuoteNo(),
                reqDTO.getQuoteDate() != null ? reqDTO.getQuoteDate() : LocalDateTime.now(),
                reqDTO.getCustomerId(),
                reqDTO.getValidityPeriod(),
                reqDTO.getRemark()
        );
    }
}

