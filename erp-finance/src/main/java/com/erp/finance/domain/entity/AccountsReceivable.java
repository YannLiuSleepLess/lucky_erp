package com.erp.finance.domain.entity;

import com.erp.finance.domain.entity.valueObject.ReceivableInfo;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 应收账款实体
 * <p>表示企业因销售业务产生的应收未收款项，包含应收信息和收款记录</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Data
public class AccountsReceivable {
    /**
     * 主键ID
     */
    private Long id;

    /**
     * 租户ID
     */
    private Long tenantId;

    /**
     * 应收账款信息
     */
    private ReceivableInfo receivableInfo;

    /**
     * 收款记录列表
     */
    private List<CollectionRecord> collectionRecords;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    public AccountsReceivable() {
    }

    /**
     * 构造应收账款对象
     *
     * @param receivableInfo    应收账款信息
     * @param collectionRecords 收款记录列表
     */
    public AccountsReceivable(ReceivableInfo receivableInfo, List<CollectionRecord> collectionRecords) {
        this.receivableInfo = receivableInfo;
        this.collectionRecords = collectionRecords;
    }

    /**
     * 添加收款记录
     *
     * @param collectionRecord 收款记录
     */
    public void addCollectionRecord(CollectionRecord collectionRecord) {
        if (collectionRecords == null) {
            collectionRecords = new ArrayList<>();
        }
        collectionRecords.add(collectionRecord);
    }
}