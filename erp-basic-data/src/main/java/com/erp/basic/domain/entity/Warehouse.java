package com.erp.basic.domain.entity;

import com.erp.basic.domain.entity.valueobject.WarehouseInfo;
import com.erp.common.constant.CommonStatusConstant;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
public class Warehouse implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long tenantId;
    private WarehouseInfo warehouseInfo;
    private Integer status;
    private LocalDateTime createTime;

    public Warehouse() {
    }

    public Warehouse(Long id, Long tenantId, WarehouseInfo warehouseInfo, Integer status) {
        this.id = id;
        this.tenantId = tenantId;
        this.warehouseInfo = warehouseInfo;
        this.status = status;
    }

    public void enable() {
        this.status = CommonStatusConstant.STATUS_ENABLED;
    }

    public void disable() {
        this.status = CommonStatusConstant.STATUS_DISABLED;
    }

    public void updateInfo(WarehouseInfo newInfo) {
        this.warehouseInfo = newInfo;
    }
}
