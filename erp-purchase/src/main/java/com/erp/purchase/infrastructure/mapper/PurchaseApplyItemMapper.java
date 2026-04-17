package com.erp.purchase.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.purchase.infrastructure.po.PurchaseApplyItemPO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface PurchaseApplyItemMapper extends BaseMapper<PurchaseApplyItemPO> {
    List<PurchaseApplyItemPO> selectByPurchaseApplyId(Long purchaseApplyId);
}
