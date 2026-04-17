package com.erp.sale.domain.repository;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.sale.application.dto.req.SaleOrderPageQueryReqDTO;
import com.erp.sale.domain.entity.SaleOrder;

import java.util.List;

/**
 * 销售订单仓储接口
 * <p>定义销售订单的数据访问操作规范，由基础设施层实现</p>
 *
 * @author ERP Team
 */
public interface SaleOrderRepository {
    /**
     * 保存销售订单
     *
     * @param saleOrder 销售订单实体
     * @return 保存后的销售订单实体
     */
    SaleOrder save(SaleOrder saleOrder);

    /**
     * 根据ID删除销售订单
     *
     * @param id 订单ID
     */
    void deleteById(Long id);

    /**
     * 根据ID查询销售订单
     *
     * @param id 订单ID
     * @return 销售订单实体
     */
    SaleOrder findById(Long id);

    /**
     * 根据客户ID查询销售订单列表
     *
     * @param customerId 客户ID
     * @return 销售订单实体列表
     */
    List<SaleOrder> findByCustomerId(Long customerId);

    /**
     * 根据状态查询销售订单列表
     *
     * @param status 订单状态
     * @return 销售订单实体列表
     */
    List<SaleOrder> findByStatus(Integer status);

    /**
     * 根据租户ID查询销售订单列表
     *
     * @param tenantId 租户ID
     * @return 销售订单实体列表
     */
    List<SaleOrder> findByTenantId(Long tenantId);

    /**
     * 分页查询销售订单
     * 支持多条件组合查询（订单编号、客户ID、状态）
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 销售订单分页数据
     */
    IPage<SaleOrder> pageQuery(SaleOrderPageQueryReqDTO queryReqDTO);
}
