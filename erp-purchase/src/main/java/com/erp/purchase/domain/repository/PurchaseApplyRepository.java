package com.erp.purchase.domain.repository;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.purchase.application.dto.req.PurchaseApplyPageQueryReqDTO;
import com.erp.purchase.domain.entity.PurchaseApply;
import com.erp.purchase.infrastructure.po.PurchaseApplyPO;

import java.util.List;

/**
 * 采购申请仓储接口
 * <p>定义采购申请的数据访问规范，遵循DDD领域驱动设计原则</p>
 *
 * @author ERP Team
 */
public interface PurchaseApplyRepository {

    /**
     * 保存采购申请
     *
     * @param purchaseApply 采购申请聚合根
     * @return 保存后的采购申请
     */
    PurchaseApply save(PurchaseApply purchaseApply);

    /**
     * 更新采购申请
     *
     * @param purchaseApply 采购申请聚合根
     */
    void update(PurchaseApply purchaseApply);

    /**
     * 根据ID删除采购申请
     *
     * @param id 采购申请ID
     */
    void deleteById(Long id);

    /**
     * 根据ID查询采购申请
     *
     * @param id 采购申请ID
     * @return 采购申请聚合根，不存在则返回null
     */
    PurchaseApply findById(Long id);

    /**
     * 根据申请人查询采购申请列表
     *
     * @param applicant 申请人
     * @return 采购申请列表
     */
    List<PurchaseApply> findByApplicant(String applicant);

    /**
     * 根据审核状态查询采购申请列表
     *
     * @param auditStatus 审核状态
     * @return 采购申请列表
     */
    List<PurchaseApply> findByAuditStatus(Integer auditStatus);

    /**
     * 根据租户ID查询采购申请列表
     *
     * @param tenantId 租户ID
     * @return 采购申请列表
     */
    List<PurchaseApply> findByTenantId(Long tenantId);

    /**
     * 查询所有采购申请列表
     *
     * @return 采购申请列表
     */
    List<PurchaseApply> findAll();

    /**
     * 分页查询采购申请
     * 支持按申请单号（模糊）、申请人（模糊）、审核状态进行组合查询
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 采购申请PO分页结果
     */
    IPage<PurchaseApplyPO> pageQuery(PurchaseApplyPageQueryReqDTO queryReqDTO);

    /**
     * 根据申请单号查询采购申请
     *
     * @param applyNo 申请单号
     * @return 采购申请聚合根，不存在则返回null
     */
    PurchaseApply findByApplyNo(String applyNo);
}
