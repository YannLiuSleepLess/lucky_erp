package com.erp.finance.domain.repository;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.finance.domain.dto.req.CollectionRecordPageQueryReqDTO;
import com.erp.finance.domain.entity.CollectionRecord;

/**
 * 收款记录仓储接口
 * <p>定义收款记录的数据访问操作，包括分页查询等方法</p>
 *
 * @author ERP System
 * @since 1.0
 */
public interface CollectionRecordRepository {
    /**
     * 分页查询收款记录
     * <p>支持多条件组合查询（收款单号、客户ID、收款方式、收款日期范围）</p>
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 收款记录分页数据
     */
    IPage<CollectionRecord> pageQuery(CollectionRecordPageQueryReqDTO queryReqDTO);

    /**
     * 统计本月收款总额（本月收款记录的金额总和）
     *
     * @param tenantId  租户ID
     * @param startDate 月开始日期
     * @param endDate   月结束日期
     * @return 本月收款总额
     */
    java.math.BigDecimal sumMonthlyCollectedAmount(Long tenantId, java.util.Date startDate, java.util.Date endDate);
}
