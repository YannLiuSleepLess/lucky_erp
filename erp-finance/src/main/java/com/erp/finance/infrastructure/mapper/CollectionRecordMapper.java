package com.erp.finance.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.finance.infrastructure.po.CollectionRecordPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Date;

@Mapper
public interface CollectionRecordMapper extends BaseMapper<CollectionRecordPO> {

    /**
     * 统计本月收款总额
     *
     * @param tenantId  租户ID
     * @param startDate 月开始日期
     * @param endDate   月结束日期
     * @return 本月收款总额
     */
    BigDecimal sumMonthlyCollectedAmount(@Param("tenantId") Long tenantId,
                                         @Param("startDate") Date startDate,
                                         @Param("endDate") Date endDate);
}