package com.erp.inventory.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.inventory.infrastructure.po.TransferOrderItemPO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface TransferOrderItemMapper extends BaseMapper<TransferOrderItemPO> {
    List<TransferOrderItemPO> selectByTransferOrderId(Long transferOrderId);
}
