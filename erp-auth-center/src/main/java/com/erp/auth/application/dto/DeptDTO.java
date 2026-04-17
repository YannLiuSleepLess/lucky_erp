package com.erp.auth.application.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 部门数据传输对象
 * 用于在层间传输部门相关数据
 *
 * @author ERP Team
 */
@Data
public class DeptDTO {
    /**
     * 部门ID
     */
    private Long id;

    /**
     * 部门名称
     */
    private String deptName;

    /**
     * 部门负责人
     */
    private String manager;

    /**
     * 联系方式
     */
    private String contact;

    /**
     * 父部门ID
     */
    private Long parentId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
