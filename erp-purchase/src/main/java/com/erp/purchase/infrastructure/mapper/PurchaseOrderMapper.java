package com.erp.purchase.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.purchase.infrastructure.po.PurchaseOrderPO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 采购订单Mapper接口
 * <p>基于MyBatis-Plus实现采购订单数据的持久层操作</p>
 *
 * @author ERP Team
 */
@Mapper
public interface PurchaseOrderMapper extends BaseMapper<PurchaseOrderPO> {
}
