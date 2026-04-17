package com.erp.purchase.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.purchase.infrastructure.po.StockInItemPO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 采购入库单明细Mapper接口
 * <p>基于MyBatis-Plus实现采购入库单明细数据的持久层操作</p>
 *
 * @author ERP Team
 */
@Mapper
public interface StockInItemMapper extends BaseMapper<StockInItemPO> {

    /**
     * 根据入库单ID查询明细列表
     *
     * @param stockInId 入库单ID
     * @return 入库单明细列表
     */
    List<StockInItemPO> selectByStockInId(Long stockInId);
}
