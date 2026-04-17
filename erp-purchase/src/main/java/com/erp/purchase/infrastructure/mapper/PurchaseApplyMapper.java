package com.erp.purchase.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.purchase.infrastructure.po.PurchaseApplyPO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 采购申请Mapper接口
 * <p>基于MyBatis-Plus实现采购申请数据的持久层操作</p>
 *
 * @author ERP Team
 */
@Mapper
public interface PurchaseApplyMapper extends BaseMapper<PurchaseApplyPO> {
}
