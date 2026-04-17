package com.erp.sale.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.sale.infrastructure.po.SaleQuoteItemPO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 销售报价项Mapper接口
 * <p>基于MyBatis-Plus的销售报价项数据访问接口</p>
 *
 * @author ERP Team
 */
@Mapper
public interface SaleQuoteItemMapper extends BaseMapper<SaleQuoteItemPO> {
    /**
     * 根据销售报价单ID查询报价项列表
     *
     * @param saleQuoteId 销售报价单ID
     * @return 报价项PO列表
     */
    List<SaleQuoteItemPO> selectBySaleQuoteId(Long saleQuoteId);
}
