package com.erp.finance.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.erp.finance.infrastructure.po.PaymentRecordPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Date;

@Mapper
public interface PaymentRecordMapper extends BaseMapper<PaymentRecordPO> {

    /**
     * 统计本月付款总额
     *
     * @param tenantId  租户ID
     * @param startDate 月开始日期
     * @param endDate   月结束日期
     * @return 本月付款总额
     */
    BigDecimal sumMonthlyPaymentAmount(@Param("tenantId") Long tenantId,
                                       @Param("startDate") Date startDate,
                                       @Param("endDate") Date endDate);
}