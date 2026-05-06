package com.erp.basic.domain.entity;

import com.erp.basic.exception.BasicDataErrorCodeEnum;
import com.erp.common.exception.BusinessException;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 物料供应商关系实体
 * <p>作为 Material 聚合根的子实体，表示物料与供应商的供应关系</p>
 *
 * @author ERP Team
 */
@Getter
@Setter
public class MaterialSupplierRelation implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 物料ID（指向聚合根）
     */
    private Long materialId;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 供应价格
     */
    private BigDecimal supplyPrice;

    /**
     * 交货天数
     */
    private Integer deliveryDays;

    /**
     * 是否默认供应商（0：否，1：是）
     */
    private Integer isDefault;

    /**
     * 状态（1：可供应，2：暂停供应，3：停止供应）
     * 注意：此状态仅表示该物料与该供应商的供应关系状态
     * 实际可用性还需结合 Supplier.cooperationStatus 判断
     */
    private Integer status;

    /**
     * 默认构造方法
     */
    public MaterialSupplierRelation() {
    }

    /**
     * 构造方法
     *
     * @param id           主键ID
     * @param materialId   物料ID
     * @param supplierId   供应商ID
     * @param supplyPrice  供应价格
     * @param deliveryDays 交货天数
     * @param isDefault    是否默认供应商
     * @param status       状态
     */
    public MaterialSupplierRelation(Long id, Long materialId, Long supplierId,
                                    BigDecimal supplyPrice, Integer deliveryDays,
                                    Integer isDefault, Integer status) {
        this.id = id;
        this.materialId = materialId;
        this.supplierId = supplierId;
        this.supplyPrice = supplyPrice;
        this.deliveryDays = deliveryDays;
        this.isDefault = isDefault != null ? isDefault : 0;
        this.status = status != null ? status : 1;
    }

    /**
     * 设置为默认供应商
     */
    public void setAsDefault() {
        this.isDefault = 1;
    }

    /**
     * 取消默认供应商
     */
    public void cancelDefault() {
        this.isDefault = 0;
    }

    /**
     * 更新供应价格
     *
     * @param newPrice 新价格
     */
    public void updateSupplyPrice(BigDecimal newPrice) {
        if (newPrice == null || newPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(BasicDataErrorCodeEnum.SUPPLIER_PRICE_INVALID);
        }
        this.supplyPrice = newPrice;
    }

    /**
     * 暂停合作
     */
    public void suspend() {
        this.status = 2;
    }

    /**
     * 恢复合作
     */
    public void resume() {
        this.status = 1;
    }

    /**
     * 终止合作
     */
    public void terminate() {
        if (this.isDefault != null && this.isDefault == 1) {
            throw new IllegalStateException("默认供应商不能直接终止，请先指定新的默认供应商");
        }
        this.status = 3;
    }
}
