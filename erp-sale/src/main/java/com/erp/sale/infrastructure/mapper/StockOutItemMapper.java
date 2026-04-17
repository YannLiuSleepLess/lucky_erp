package com.erp.sale.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.sale.infrastructure.po.StockOutItemPO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 销售出库单项Mapper接口
 * <p>基于MyBatis-Plus的销售出库项数据访问接口</p>
 *
 * @author ERP Team
 */
@Mapper
public interface StockOutItemMapper extends BaseMapper<StockOutItemPO> {
    /**
     * 根据销售出库单ID查询出库项列表
     *
     * @param stockOutId 销售出库单ID
     * @return 出库项PO列表
     */
    List<StockOutItemPO> selectByStockOutId(Long stockOutId);
}
