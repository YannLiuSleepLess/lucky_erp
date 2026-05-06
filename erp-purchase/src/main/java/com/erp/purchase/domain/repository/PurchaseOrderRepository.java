package com.erp.purchase.domain.repository;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.purchase.domain.dto.req.PurchaseOrderPageQueryReqDTO;
import com.erp.purchase.domain.entity.PurchaseOrder;

import java.util.List;

/**
 * 采购订单仓储接口
 * <p>定义采购订单的数据访问规范，遵循DDD领域驱动设计原则</p>
 *
 * @author ERP Team
 */
public interface PurchaseOrderRepository {

    /**
     * 保存采购订单
     *
     * @param purchaseOrder 采购订单聚合根
     * @return 保存后的采购订单
     */
    PurchaseOrder save(PurchaseOrder purchaseOrder);

    /**
     * 更新采购订单
     *
     * @param purchaseOrder 采购订单聚合根
     */
    void update(PurchaseOrder purchaseOrder);

    /**
     * 根据ID删除采购订单
     *
     * @param id 采购订单ID
     */
    void deleteById(Long id);

    /**
     * 根据ID查询采购订单
     *
     * @param id 采购订单ID
     * @return 采购订单聚合根，不存在则返回null
     */
    PurchaseOrder findById(Long id);

    /**
     * 根据供应商ID查询采购订单列表
     *
     * @param supplierId 供应商ID
     * @return 采购订单列表
     */
    List<PurchaseOrder> findBySupplierId(Long supplierId);

    /**
     * 根据状态查询采购订单列表
     *
     * @param status 订单状态
     * @return 采购订单列表
     */
    List<PurchaseOrder> findByStatus(Integer status);

    /**
     * 根据租户ID查询采购订单列表
     *
     * @param tenantId 租户ID
     * @return 采购订单列表
     */
    List<PurchaseOrder> findByTenantId(Long tenantId);

    /**
     * 查询所有采购订单列表
     *
     * @return 采购订单列表
     */
    List<PurchaseOrder> findAll();

    /**
     * 分页查询采购订单
     * 支持按订单号（模糊）、供应商ID、订单状态进行组合查询
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 采购订单聚合根分页结果
     */
    IPage<PurchaseOrder> pageQuery(PurchaseOrderPageQueryReqDTO queryReqDTO);

    /**
     * 根据订单号查询采购订单
     *
     * @param orderNo 订单号
     * @return 采购订单聚合根，不存在则返回null
     */
    PurchaseOrder findByOrderNo(String orderNo);

    /**
     * 统计采购申请关联的订单状态
     * <p>通过SQL聚合查询，返回订单总数、已审核数、已拒绝数</p>
     *
     * @param applyId 采购申请ID
     * @return 包含totalCount、auditedCount、rejectedCount的Map
     */
    java.util.Map<String, Long> countOrderStatusByApplyId(Long applyId);
}
