package com.erp.finance.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.finance.infrastructure.po.AccountsPayablePO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AccountsPayableMapper extends BaseMapper<AccountsPayablePO> {
}