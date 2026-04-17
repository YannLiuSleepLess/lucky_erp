package com.erp.auth.domain.entity;

import com.erp.auth.domain.entity.valueobject.DeptInfo;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 部门实体
 * 代表系统中的组织架构部门
 *
 * @author ERP Team
 */
@Data
public class Dept {
    /**
     * 部门ID
     */
    private Long id;

    /**
     * 部门信息，包含部门名称、编码等
     */
    private DeptInfo deptInfo;

    /**
     * 所属租户ID
     */
    private Long tenantId;

    /**
     * 创建时间（用于分页查询展示）
     */
    private LocalDateTime createTime;
}
