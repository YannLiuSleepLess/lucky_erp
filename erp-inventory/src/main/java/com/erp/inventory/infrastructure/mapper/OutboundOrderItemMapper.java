package com.erp.inventory.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.inventory.infrastructure.po.OutboundOrderItemPO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface OutboundOrderItemMapper extends BaseMapper<OutboundOrderItemPO> {
    List<OutboundOrderItemPO> selectByOutboundOrderId(Long outboundOrderId);
}
