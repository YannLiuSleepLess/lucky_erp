package com.erp.purchase.domain.repository;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.purchase.application.dto.req.StockInPageQueryReqDTO;
import com.erp.purchase.domain.entity.StockIn;
import com.erp.purchase.infrastructure.po.StockInPO;

import java.util.List;

/**
 * 采购入库单仓储接口
 * <p>定义采购入库单的数据访问规范，遵循DDD领域驱动设计原则</p>
 *
 * @author ERP Team
 */
public interface StockInRepository {

    /**
     * 保存采购入库单
     *
     * @param stockIn 采购入库单聚合根
     * @return 保存后的采购入库单
     */
    StockIn save(StockIn stockIn);

    /**
     * 更新采购入库单
     *
     * @param stockIn 采购入库单聚合根
     */
    void update(StockIn stockIn);

    /**
     * 根据ID删除采购入库单
     *
     * @param id 采购入库单ID
     */
    void deleteById(Long id);

    /**
     * 根据ID查询采购入库单
     *
     * @param id 采购入库单ID
     * @return 采购入库单聚合根，不存在则返回null
     */
    StockIn findById(Long id);

    /**
     * 根据采购订单ID查询采购入库单列表
     *
     * @param purchaseOrderId 采购订单ID
     * @return 采购入库单列表
     */
    List<StockIn> findByPurchaseOrderId(Long purchaseOrderId);

    /**
     * 根据供应商ID查询采购入库单列表
     *
     * @param supplierId 供应商ID
     * @return 采购入库单列表
     */
    List<StockIn> findBySupplierId(Long supplierId);

    /**
     * 根据状态查询采购入库单列表
     *
     * @param status 状态
     * @return 采购入库单列表
     */
    List<StockIn> findByStatus(Integer status);

    /**
     * 根据仓库ID查询采购入库单列表
     *
     * @param warehouseId 仓库ID
     * @return 采购入库单列表
     */
    List<StockIn> findByWarehouseId(Long warehouseId);

    /**
     * 查询所有采购入库单列表
     *
     * @return 采购入库单列表
     */
    List<StockIn> findAll();

    /**
     * 分页查询采购入库单
     * 支持按入库单号（模糊）、供应商ID、采购订单ID、仓库ID、状态进行组合查询
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 采购入库单PO分页结果
     */
    IPage<StockInPO> pageQuery(StockInPageQueryReqDTO queryReqDTO);
}
