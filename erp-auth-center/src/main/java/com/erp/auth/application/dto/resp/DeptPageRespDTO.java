package com.erp.auth.application.dto.resp;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 部门分页响应DTO
 * 用于返回部门分页查询的结果数据
 *
 * @author ERP Team
 */
@Data
public class DeptPageRespDTO {
    /**
     * 总记录数
     */
    private Long total;

    /**
     * 总页数
     */
    private Long pages;

    /**
     * 当前页码
     */
    private Integer pageNum;

    /**
     * 每页大小
     */
    private Integer pageSize;

    /**
     * 部门列表数据
     */
    private List<DeptItemDTO> list;

    /**
     * 部门项DTO
     */
    @Data
    public static class DeptItemDTO {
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
}
