package com.erp.basic.domain.entity;

import com.erp.basic.domain.entity.valueobject.CustomerInfo;
import com.erp.basic.exception.BasicDataErrorCodeEnum;
import com.erp.common.constant.CommonStatusConstant;
import com.erp.common.exception.BusinessException;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 客户聚合根
 * 负责管理客户相关的业务规则和不变性约束
 *
 * @author ERP Team
 */
@Getter
@Setter
public class Customer implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long tenantId;
    private CustomerInfo customerInfo;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Long createdBy;
    private Long updatedBy;

    protected Customer() {
    }

    public Customer(Long id, Long tenantId, CustomerInfo customerInfo, Integer status) {
        this.id = id;
        this.tenantId = tenantId;
        this.customerInfo = customerInfo;
        this.status = status != null ? status : CommonStatusConstant.STATUS_ENABLED;
    }

    /**
     * 启用客户
     */
    public void enable() {
        if (this.status != null && this.status == CommonStatusConstant.STATUS_ENABLED) {
            throw new BusinessException(BasicDataErrorCodeEnum.CUSTOMER_ALREADY_ENABLED);
        }
        this.status = CommonStatusConstant.STATUS_ENABLED;
    }

    /**
     * 禁用客户
     */
    public void disable() {
        if (this.status != null && this.status == CommonStatusConstant.STATUS_DISABLED) {
            throw new BusinessException(BasicDataErrorCodeEnum.CUSTOMER_ALREADY_DISABLED);
        }
        this.status = CommonStatusConstant.STATUS_DISABLED;
    }

    /**
     * 更新客户信息
     *
     * @param newInfo 新的客户信息
     */
    public void updateInfo(CustomerInfo newInfo) {
        if (newInfo == null) {
            throw new BusinessException(BasicDataErrorCodeEnum.CUSTOMER_INFO_REQUIRED);
        }
        this.customerInfo = newInfo;
    }

    /**
     * 检查客户是否有效(已启用)
     *
     * @return true-有效, false-无效
     */
    public boolean isValid() {
        return this.status != null && this.status == CommonStatusConstant.STATUS_ENABLED;
    }
}
