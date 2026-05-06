package com.erp.basic.domain.entity;

import com.erp.basic.domain.entity.valueobject.MaterialInfo;
import com.erp.basic.exception.BasicDataErrorCodeEnum;
import com.erp.common.constant.CommonStatusConstant;
import com.erp.common.exception.BusinessException;
import lombok.Getter;
import lombok.Setter;
import org.springframework.util.CollectionUtils;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Material implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long tenantId;
    private MaterialInfo materialInfo;
    private Integer status;
    private LocalDateTime createTime;

    /**
     * 供应商关系列表（子实体集合）
     */
    private List<MaterialSupplierRelation> supplierRelations = new ArrayList<>();

    public Material() {
    }

    public Material(Long id, Long tenantId, MaterialInfo materialInfo, Integer status) {
        this.id = id;
        this.tenantId = tenantId;
        this.materialInfo = materialInfo;
        this.status = status;
    }

    public void enable() {
        // 校验1:必须有供应商关系
        if (CollectionUtils.isEmpty(supplierRelations)) {
            throw new BusinessException(BasicDataErrorCodeEnum.MATERIAL_NO_SUPPLIER);
        }

        // 校验2:必须设置默认供应商
        MaterialSupplierRelation defaultSupplier = getDefaultSupplier();
        if (defaultSupplier == null) {
            throw new BusinessException(BasicDataErrorCodeEnum.MATERIAL_NO_DEFAULT_SUPPLIER);
        }

        // 校验3:默认供应商的供应关系状态必须是"可供应"
        if (defaultSupplier.getStatus() != 1) {
            throw new BusinessException(BasicDataErrorCodeEnum.MATERIAL_DEFAULT_SUPPLIER_NOT_AVAILABLE);
        }

        // 校验4:默认供应商本身必须是"启用"状态(需要在应用层或领域服务中校验)
        // 这里只检查供应关系,供应商状态由调用方保证

        this.status = CommonStatusConstant.STATUS_ENABLED;
    }

    public void disable() {
        this.status = CommonStatusConstant.STATUS_DISABLED;
    }

    public void updateInfo(MaterialInfo newInfo) {
        this.materialInfo = newInfo;
    }

    /**
     * 添加供应商
     *
     * @param supplierId   供应商ID
     * @param supplyPrice  供应价格
     * @param deliveryDays 交货天数
     */
    public void addSupplier(Long supplierId, BigDecimal supplyPrice, Integer deliveryDays) {
        // 业务规则：检查是否已存在
        if (supplierRelations.stream()
                .anyMatch(r -> r.getSupplierId().equals(supplierId))) {
            throw new BusinessException(BasicDataErrorCodeEnum.MATERIAL_SUPPLIER_DUPLICATE);
        }

        MaterialSupplierRelation relation = new MaterialSupplierRelation(
                null, this.id, supplierId, supplyPrice, deliveryDays, 0, 1
        );
        this.supplierRelations.add(relation);
    }

    /**
     * 移除供应商
     *
     * @param supplierId 供应商ID
     */
    public void removeSupplier(Long supplierId) {
        MaterialSupplierRelation relation = supplierRelations.stream()
                .filter(r -> r.getSupplierId().equals(supplierId))
                .findFirst()
                .orElseThrow(() -> new BusinessException(BasicDataErrorCodeEnum.MATERIAL_SUPPLIER_RELATION_NOT_FOUND));

        // 业务规则：默认供应商不能直接删除
        if (relation.getIsDefault() != null && relation.getIsDefault() == 1) {
            throw new IllegalStateException("默认供应商不能直接删除，请先指定新的默认供应商");
        }

        this.supplierRelations.remove(relation);
    }

    /**
     * 获取默认供应商
     *
     * @return 默认供应商关系，如果没有则返回null
     */
    public MaterialSupplierRelation getDefaultSupplier() {
        return supplierRelations.stream()
                .filter(r -> r.getIsDefault() != null && r.getIsDefault() == 1)
                .findFirst()
                .orElse(null);
    }

    /**
     * 设置默认供应商
     *
     * @param supplierId 供应商ID
     */
    public void setDefaultSupplier(Long supplierId) {
        // 查找目标供应商关系
        MaterialSupplierRelation target = supplierRelations.stream()
                .filter(r -> r.getSupplierId().equals(supplierId))
                .findFirst()
                .orElseThrow(() -> new BusinessException(BasicDataErrorCodeEnum.MATERIAL_SUPPLIER_RELATION_NOT_FOUND));

        // 校验:只有"可供应"状态才能设为默认
        if (target.getStatus() != 1) {
            throw new BusinessException(BasicDataErrorCodeEnum.SUPPLIER_RELATION_NOT_AVAILABLE);
        }

        // 取消所有默认标记
        supplierRelations.forEach(r -> r.cancelDefault());

        // 设置新的默认供应商
        target.setAsDefault();
    }
}
