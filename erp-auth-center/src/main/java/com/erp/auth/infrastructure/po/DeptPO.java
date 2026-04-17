package com.erp.auth.infrastructure.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.erp.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 部门表
 * 对应数据库表：dept
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dept")
public class DeptPO extends BaseEntity {
    /**
     * 部门名称
     */
    @TableField("dept_name")
    private String deptName;
    /**
     * 负责人
     */
    @TableField("manager")
    private String manager;
    /**
     * 联系方式
     */
    @TableField("contact")
    private String contact;
    /**
     * 父部门ID
     */
    @TableField("parent_id")
    private Long parentId;
}