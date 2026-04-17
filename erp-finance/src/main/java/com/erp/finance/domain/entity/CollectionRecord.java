package com.erp.finance.domain.entity;

import com.erp.finance.domain.entity.valueObject.CollectionInfo;
import lombok.Data;

/**
 * 收款记录实体
 * <p>记录客户付款的详细信息，包括收款信息和关联的应收账款</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Data
public class CollectionRecord {
    /**
     * 主键ID
     */
    private Long id;

    /**
     * 租户ID
     */
    private Long tenantId;

    /**
     * 收款信息
     */
    private CollectionInfo collectionInfo;

    /**
     * 关联的应收账款ID
     */
    private Long accountsReceivableId;

    public CollectionRecord() {
    }

    /**
     * 构造收款记录对象
     *
     * @param collectionInfo       收款信息
     * @param accountsReceivableId 关联的应收账款ID
     */
    public CollectionRecord(CollectionInfo collectionInfo, Long accountsReceivableId) {
        this.collectionInfo = collectionInfo;
        this.accountsReceivableId = accountsReceivableId;
    }
}