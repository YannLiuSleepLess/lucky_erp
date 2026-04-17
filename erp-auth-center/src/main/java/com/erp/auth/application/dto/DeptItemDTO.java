package com.erp.auth.application.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 部门项数据传输对象
 * 用于分页查询返回的部门列表项
 *
 * @author ERP Team
 */
@Data
public class DeptItemDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 部门ID
     */
    private Long id;

    /**
     * 部门名称
     */
    private String deptName;

    /**
     * 负责人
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
