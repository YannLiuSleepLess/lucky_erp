package com.erp.inventory.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.inventory.infrastructure.po.InventoryCheckPO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface InventoryCheckMapper extends BaseMapper<InventoryCheckPO> {
}
