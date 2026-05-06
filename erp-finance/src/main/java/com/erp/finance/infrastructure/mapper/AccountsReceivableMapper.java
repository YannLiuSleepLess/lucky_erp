package com.erp.finance.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.finance.infrastructure.po.AccountsReceivablePO;
import com.erp.finance.infrastructure.po.AccountsReceivableStatisticsPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;

@Mapper
public interface AccountsReceivableMapper extends BaseMapper<AccountsReceivablePO> {

    /**
     * 统计应收账款各项指标（单次SQL查询）
     *
     * @param tenantId    租户ID
     * @param startDate   本月开始日期
     * @param endDate     本月结束日期
     * @param currentDate 当前日期
     * @return 统计结果
     */
    AccountsReceivableStatisticsPO getStatistics(@Param("tenantId") Long tenantId,
                                                 @Param("startDate") Date startDate,
                                                 @Param("endDate") Date endDate,
                                                 @Param("currentDate") Date currentDate);
}