package com.erp.inventory.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.inventory.infrastructure.po.InventoryCheckItemPO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface InventoryCheckItemMapper extends BaseMapper<InventoryCheckItemPO> {
    List<InventoryCheckItemPO> selectByInventoryCheckId(Long inventoryCheckId);
}
