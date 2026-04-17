package com.erp.sale.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.sale.infrastructure.po.SaleOrderPO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 销售订单Mapper接口
 * <p>基于MyBatis-Plus的销售订单数据访问接口</p>
 *
 * @author ERP Team
 */
@Mapper
public interface SaleOrderMapper extends BaseMapper<SaleOrderPO> {
}
