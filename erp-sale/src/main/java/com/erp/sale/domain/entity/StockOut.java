package com.erp.sale.domain.entity;

import com.erp.sale.domain.entity.valueobject.StockOutInfo;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 销售出库单实体
 * <p>表示销售业务中的出库单聚合根，包含出库单基本信息和出库项列表</p>
 *
 * @author ERP Team
 */
@Data
public class StockOut {
    /**
     * 出库单ID
     */
    private Long id;

    /**
     * 租户ID
     */
    private Long tenantId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 出库单信息值对象
     */
    private StockOutInfo stockOutInfo;

    /**
     * 出库项列表
     */
    private List<StockOutItem> items;
}
