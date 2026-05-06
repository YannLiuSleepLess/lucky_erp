package com.erp.purchase.domain.entity;

import com.erp.purchase.constant.PurchaseApplyStatusConstant;
import com.erp.purchase.domain.entity.valueobject.ApplyInfo;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 采购申请聚合根
 * <p>表示一个采购申请，包含申请信息和申请明细列表</p>
 *
 * @author ERP Team
 */
@Getter
@Setter
public class PurchaseApply implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 租户ID
     */
    private Long tenantId;

    /**
     * 申请信息值对象
     */
    private ApplyInfo applyInfo;

    /**
     * 执行状态（1：未开始，2：处理中，3：全部完成，4：部分拒绝，5：全部拒绝）
     */
    private Integer executionStatus;

    /**
     * 申请明细列表
     */
    private List<PurchaseApplyItem> items = new ArrayList<>();

    /**
     * 默认构造方法
     */
    public PurchaseApply() {
    }

    /**
     * 构造方法
     *
     * @param id        主键ID
     * @param tenantId  租户ID
     * @param applyInfo 申请信息
     */
    public PurchaseApply(Long id, Long tenantId, ApplyInfo applyInfo) {
        this.id = id;
        this.tenantId = tenantId;
        this.applyInfo = applyInfo;
    }

    /**
     * 添加申请明细
     *
     * @param item 申请明细
     */
    public void addItem(PurchaseApplyItem item) {
        this.items.add(item);
    }

    /**
     * 审核通过
     * <p>将申请状态更新为已通过</p>
     */
    public void audit() {
        if (applyInfo != null) {
            this.applyInfo = new ApplyInfo(
                    applyInfo.getApplyNo(),
                    applyInfo.getApplyDate(),
                    applyInfo.getApplicant(),
                    applyInfo.getApplicantName(),
                    PurchaseApplyStatusConstant.AUDIT_STATUS_APPROVED,
                    applyInfo.getTotalAmount(),
                    applyInfo.getRemark()
            );
        }
    }

    /**
     * 拒绝申请
     * <p>将申请状态更新为已拒绝</p>
     */
    public void reject() {
        if (applyInfo != null) {
            this.applyInfo = new ApplyInfo(
                    applyInfo.getApplyNo(),
                    applyInfo.getApplyDate(),
                    applyInfo.getApplicant(),
                    applyInfo.getApplicantName(),
                    PurchaseApplyStatusConstant.AUDIT_STATUS_REJECTED,
                    applyInfo.getTotalAmount(),
                    applyInfo.getRemark()
            );
        }
    }

    /**
     * 更新申请信息
     *
     * @param newInfo 新的申请信息
     */
    public void updateApplyInfo(ApplyInfo newInfo) {
        this.applyInfo = newInfo;
    }
}
