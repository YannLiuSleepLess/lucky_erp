package com.erp.sale.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.sale.infrastructure.po.SaleOrderItemPO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 销售订单项Mapper接口
 * <p>基于MyBatis-Plus的销售订单项数据访问接口</p>
 *
 * @author ERP Team
 */
@Mapper
public interface SaleOrderItemMapper extends BaseMapper<SaleOrderItemPO> {
    /**
     * 根据销售订单ID查询订单项列表
     *
     * @param saleOrderId 销售订单ID
     * @return 订单项PO列表
     */
    List<SaleOrderItemPO> selectBySaleOrderId(Long saleOrderId);
}
