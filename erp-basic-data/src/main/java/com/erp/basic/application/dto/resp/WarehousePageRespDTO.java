package com.erp.basic.application.dto.resp;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 仓库分页响应DTO
 * 用于返回仓库分页查询的结果数据
 *
 * @author ERP Team
 */
@Data
public class WarehousePageRespDTO implements Serializable {
    private static final long serialVersionUID = 1L;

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
     * 仓库列表数据
     */
    private List<WarehouseItemDTO> list;

    /**
     * 仓库项DTO
     */
    @Data
    public static class WarehouseItemDTO implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 仓库ID
         */
        private Long id;

        /**
         * 仓库名称
         */
        private String warehouseName;

        /**
         * 仓库编码
         */
        private String warehouseCode;

        /**
         * 区域
         */
        private String region;

        /**
         * 地址
         */
        private String address;

        /**
         * 负责人
         */
        private String manager;

        /**
         * 联系电话
         */
        private String contactPhone;

        /**
         * 存储容量
         */
        private BigDecimal storageCapacity;

        /**
         * 允许负库存（0：不允许，1：允许）
         */
        private Integer allowNegativeInventory;

        /**
         * 状态：1-启用，2-禁用
         */
        private Integer status;

        /**
         * 创建时间
         */
        private LocalDateTime createTime;
    }
}
