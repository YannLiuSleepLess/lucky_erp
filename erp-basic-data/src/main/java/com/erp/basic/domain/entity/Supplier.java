package com.erp.basic.domain.entity;

import com.erp.basic.domain.entity.valueobject.SupplierInfo;
import com.erp.basic.exception.BasicDataErrorCodeEnum;
import com.erp.common.constant.CommonStatusConstant;
import com.erp.common.exception.BusinessException;
import lombok.Getter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 供应商聚合根
 * 负责管理供应商相关的业务规则和不变性约束
 *
 * @author ERP Team
 */
@Getter
public class Supplier implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long tenantId;
    private SupplierInfo supplierInfo;
    private Integer status;
    private LocalDateTime createTime;

    protected Supplier() {
    }

    public Supplier(Long id, Long tenantId, SupplierInfo supplierInfo, Integer status) {
        this.id = id;
        this.tenantId = tenantId;
        this.supplierInfo = supplierInfo;
        this.status = status != null ? status : CommonStatusConstant.STATUS_ENABLED;
    }

    /**
     * 启用供应商
     */
    public void enable() {
        if (this.status != null && this.status == CommonStatusConstant.STATUS_ENABLED) {
            throw new BusinessException(BasicDataErrorCodeEnum.SUPPLIER_ALREADY_ENABLED);
        }
        this.status = CommonStatusConstant.STATUS_ENABLED;
    }

    /**
     * 禁用供应商
     */
    public void disable() {
        if (this.status != null && this.status == CommonStatusConstant.STATUS_DISABLED) {
            throw new BusinessException(BasicDataErrorCodeEnum.SUPPLIER_ALREADY_DISABLED);
        }
        this.status = CommonStatusConstant.STATUS_DISABLED;
    }

    /**
     * 更新供应商信息
     *
     * @param newInfo 新的供应商信息
     */
    public void updateInfo(SupplierInfo newInfo) {
        if (newInfo == null) {
            throw new BusinessException(BasicDataErrorCodeEnum.SUPPLIER_INFO_REQUIRED);
        }
        this.supplierInfo = newInfo;
    }

    /**
     * 检查供应商是否有效(已启用)
     *
     * @return true-有效, false-无效
     */
    public boolean isValid() {
        return this.status != null && this.status == CommonStatusConstant.STATUS_ENABLED;
    }
}
