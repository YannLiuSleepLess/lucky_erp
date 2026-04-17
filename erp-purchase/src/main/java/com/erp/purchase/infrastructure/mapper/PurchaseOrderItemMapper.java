package com.erp.purchase.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.purchase.infrastructure.po.PurchaseOrderItemPO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface PurchaseOrderItemMapper extends BaseMapper<PurchaseOrderItemPO> {
    List<PurchaseOrderItemPO> selectByPurchaseOrderId(Long purchaseOrderId);
}
