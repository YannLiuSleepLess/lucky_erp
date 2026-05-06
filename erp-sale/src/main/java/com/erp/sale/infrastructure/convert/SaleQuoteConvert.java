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
            @Mapping(target = "quoteInfo.quoteNo", source = "quoteNo"),
            @Mapping(target = "quoteInfo.quoteDate", source = "quoteDate"),
            @Mapping(target = "quoteInfo.customerId", source = "customerId"),
            @Mapping(target = "quoteInfo.customerName", source = "customerName"),
            @Mapping(target = "quoteInfo.status", source = "status"),
            @Mapping(target = "quoteInfo.validityPeriod", source = "validityPeriod"),
            @Mapping(target = "quoteInfo.remark", source = "remark")
    })
    SaleQuote saleQuotePOToEntity(SaleQuotePO saleQuotePO);

    /**
     * 将销售报价PO和明细项PO列表转换为实体对象（包含明细项）
     *
     * @param saleQuotePO      销售报价PO
     * @param saleQuoteItemPOs 报价项PO列表
     * @return 销售报价实体
     */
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
            @Mapping(target = "customerName", source = "quoteInfo.customerName"),
            @Mapping(target = "status", source = "quoteInfo.status"),
            @Mapping(target = "validityPeriod", source = "quoteInfo.validityPeriod"),
            @Mapping(target = "remark", source = "quoteInfo.remark")
    })
    SaleQuotePO saleQuoteToPO(SaleQuote saleQuote);

    /**
     * 将报价项实体转换为PO（不设置外键）
     *
     * @param saleQuoteItem 报价项实体
     * @return 报价项PO
     */
    SaleQuoteItemPO saleQuoteItemToPO(SaleQuoteItem saleQuoteItem);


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
                saleQuotePO.getCustomerName(),
                saleQuotePO.getStatus(),
                saleQuotePO.getValidityPeriod(),
                saleQuotePO.getRemark()
        );
    }
}

