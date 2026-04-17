package com.erp.sale.infrastructure.convert;

import com.erp.sale.domain.entity.SaleQuote;
import com.erp.sale.domain.entity.SaleQuoteItem;
import com.erp.sale.domain.entity.valueobject.SaleQuoteInfo;
import com.erp.sale.infrastructure.po.SaleQuoteItemPO;
import com.erp.sale.infrastructure.po.SaleQuotePO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 销售报价对象转换器（基础设施层）
 * <p>负责销售报价Entity与PO之间的转换，用于持久化层数据映射</p>
 *
 * @author ERP Team
 */
@Mapper
public interface SaleQuoteConvert {
    /**
     * 获取单例实例
     */
    SaleQuoteConvert INSTANCE = Mappers.getMapper(SaleQuoteConvert.class);

    /**
     * 将销售报价PO转换为实体对象（不包含明细项）
     *
     * @param saleQuotePO 销售报价PO
     * @return 销售报价实体
     */
    @Mappings({
            @Mapping(target = "items", ignore = true),
            @Mapping(target = "quoteInfo", expression = "java(mapToSaleQuoteInfo(saleQuotePO))")
    })
    SaleQuote saleQuotePOToEntity(SaleQuotePO saleQuotePO);

    /**
     * 将销售报价PO和明细项PO列表转换为实体对象（包含明细项）
     *
     * @param saleQuotePO      销售报价PO
     * @param saleQuoteItemPOs 报价项PO列表
     * @return 销售报价实体
     */
    @Mappings({
            @Mapping(target = "items", source = "items"),
            @Mapping(target = "quoteInfo", expression = "java(mapToSaleQuoteInfo(saleQuotePO))")
    })
    default SaleQuote saleQuotePOToEntity(SaleQuotePO saleQuotePO, List<SaleQuoteItemPO> saleQuoteItemPOs) {
        SaleQuote saleQuote = saleQuotePOToEntity(saleQuotePO);
        if (saleQuoteItemPOs != null && !saleQuoteItemPOs.isEmpty()) {
            saleQuote.setItems(saleQuoteItemPOsToEntities(saleQuoteItemPOs));
        }
        return saleQuote;
    }

    /**
     * 将销售报价实体转换为PO
     *
     * @param saleQuote 销售报价实体
     * @return 销售报价PO
     */
    @Mappings({
            @Mapping(target = "quoteNo", source = "quoteInfo.quoteNo"),
            @Mapping(target = "quoteDate", source = "quoteInfo.quoteDate"),
            @Mapping(target = "customerId", source = "quoteInfo.customerId"),
            @Mapping(target = "validityPeriod", source = "quoteInfo.validityPeriod"),
            @Mapping(target = "remark", source = "quoteInfo.remark")
    })
    SaleQuotePO saleQuoteToPO(SaleQuote saleQuote);

    /**
     * 将报价项实体列表转换为PO列表
     * <p>同时设置报价项的外键（销售报价单ID）</p>
     *
     * @param items 报价项实体列表
     * @return 报价项PO列表
     */
    @Mappings({
            @Mapping(target = "saleQuoteId", source = "saleQuote.id")
    })
    List<SaleQuoteItemPO> saleQuoteItemsToPOs(List<SaleQuoteItem> items);

    /**
     * 将销售报价实体中的报价项转换为PO列表
     *
     * @param saleQuote 销售报价实体
     * @return 报价项PO列表
     */
    default List<SaleQuoteItemPO> saleQuoteItemsToPOs(SaleQuote saleQuote) {
        if (saleQuote == null || saleQuote.getItems() == null) {
            return null;
        }
        return saleQuoteItemsToPOs(saleQuote.getItems());
    }

    /**
     * 将报价项PO转换为实体对象
     *
     * @param saleQuoteItemPO 报价项PO
     * @return 报价项实体
     */
    SaleQuoteItem saleQuoteItemPOToEntity(SaleQuoteItemPO saleQuoteItemPO);

    /**
     * 将报价项PO列表转换为实体列表
     *
     * @param saleQuoteItemPOs 报价项PO列表
     * @return 报价项实体列表
     */
    List<SaleQuoteItem> saleQuoteItemPOsToEntities(List<SaleQuoteItemPO> saleQuoteItemPOs);

    /**
     * 将报价项实体转换为PO
     *
     * @param saleQuoteItem 报价项实体
     * @return 报价项PO
     */
    SaleQuoteItemPO saleQuoteItemToPO(SaleQuoteItem saleQuoteItem);

    /**
     * 将PO映射为SaleQuoteInfo值对象
     *
     * @param saleQuotePO 销售报价PO
     * @return SaleQuoteInfo值对象
     */
    default SaleQuoteInfo mapToSaleQuoteInfo(SaleQuotePO saleQuotePO) {
        if (saleQuotePO == null) {
            return null;
        }
        return new SaleQuoteInfo(
                saleQuotePO.getQuoteNo(),
                saleQuotePO.getQuoteDate(),
                saleQuotePO.getCustomerId(),
                saleQuotePO.getValidityPeriod(),
                saleQuotePO.getRemark()
        );
    }
}

