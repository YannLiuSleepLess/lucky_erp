package com.erp.auth.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 租户表
 * 对应数据库表：tenant
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tenant")
public class TenantPO extends BaseEntity {
    /**
     * 租户自定义ID
     */
    @TableField("tenant_custom_id")
    private String tenantCustomId;
    /**
     * 租户名称
     */
    @TableField("tenant_name")
    private String tenantName;
    /**
     * 租户代码
     */
    @TableField("tenant_code")
    private String tenantCode;
    /**
     * 联系人
     */
    @TableField("contact")
    private String contact;
    /**
     * 联系电话
     */
    @TableField("contact_phone")
    private String contactPhone;
    /**
     * 状态
     */
    @TableField("status")
    private Integer status;
}
