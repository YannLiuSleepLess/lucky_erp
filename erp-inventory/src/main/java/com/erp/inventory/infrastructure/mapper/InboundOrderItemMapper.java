package com.erp.inventory.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.inventory.infrastructure.po.InboundOrderItemPO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface InboundOrderItemMapper extends BaseMapper<InboundOrderItemPO> {
    List<InboundOrderItemPO> selectByInboundOrderId(Long inboundOrderId);
}
