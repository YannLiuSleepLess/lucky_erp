package com.erp.finance.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.finance.infrastructure.po.AccountsReceivablePO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AccountsReceivableMapper extends BaseMapper<AccountsReceivablePO> {
}