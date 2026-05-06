package com.erp.inventory.domain.dto.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 库存查询请求DTO
 * 用于根据仓库ID和物料关键字查询库存
 *
 * @author ERP Team
 */
@Data
public class InventoryQueryReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 仓库ID（必填）
     */
    @NotNull(message = "仓库ID不能为空")
    private Long warehouseId;

    /**
     * 物料关键字（物料编码或名称，模糊查询）
     */
    private String materialKeyword;
}
