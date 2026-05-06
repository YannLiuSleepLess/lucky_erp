package com.erp.finance.domain.repository;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.finance.domain.dto.req.PaymentRecordPageQueryReqDTO;
import com.erp.finance.domain.entity.PaymentRecord;

/**
 * 付款记录仓储接口
 * <p>定义付款记录的数据访问操作，包括分页查询等方法</p>
 *
 * @author ERP System
 * @since 1.0
 */
public interface PaymentRecordRepository {
    /**
     * 分页查询付款记录
     * <p>支持多条件组合查询（付款单号、付款方式、付款日期范围）</p>
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 付款记录分页数据
     */
    IPage<PaymentRecord> pageQuery(PaymentRecordPageQueryReqDTO queryReqDTO);

    /**
     * 统计本月付款总额
     *
     * @param tenantId  租户ID
     * @param startDate 月开始日期
     * @param endDate   月结束日期
     * @return 本月付款总额
     */
    java.math.BigDecimal sumMonthlyPaymentAmount(Long tenantId, java.util.Date startDate, java.util.Date endDate);
}
