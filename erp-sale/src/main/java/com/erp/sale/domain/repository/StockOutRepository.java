package com.erp.sale.domain.repository;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.sale.domain.dto.req.StockOutPageQueryReqDTO;
import com.erp.sale.domain.entity.StockOut;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 销售出库单仓储接口
 * <p>定义销售出库单的数据访问操作规范，由基础设施层实现</p>
 *
 * @author ERP Team
 */
public interface StockOutRepository {
    /**
     * 保存销售出库单
     *
     * @param stockOut 销售出库单实体
     * @return 保存后的销售出库单实体
     */
    StockOut save(StockOut stockOut);

    /**
     * 根据ID删除销售出库单
     *
     * @param id 出库单ID
     */
    void deleteById(Long id);

    /**
     * 根据ID查询销售出库单
     *
     * @param id 出库单ID
     * @return 销售出库单实体
     */
    StockOut findById(Long id);

    /**
     * 根据客户ID查询销售出库单列表
     *
     * @param customerId 客户ID
     * @return 销售出库单实体列表
     */
    List<StockOut> findByCustomerId(Long customerId);

    /**
     * 根据销售订单ID查询销售出库单列表
     *
     * @param saleOrderId 销售订单ID
     * @return 销售出库单实体列表
     */
    List<StockOut> findBySaleOrderId(Long saleOrderId);

    /**
     * 根据状态查询销售出库单列表
     *
     * @param status 出库单状态
     * @return 销售出库单实体列表
     */
    List<StockOut> findByStatus(Integer status);

    /**
     * 根据租户ID查询销售出库单列表
     *
     * @param tenantId 租户ID
     * @return 销售出库单实体列表
     */
    List<StockOut> findByTenantId(Long tenantId);

    /**
     * 分页查询销售出库单
     * 支持多条件组合查询（出库单编号、客户ID、销售订单ID、仓库ID、状态）
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 销售出库单分页数据
     */
    IPage<StockOut> pageQuery(StockOutPageQueryReqDTO queryReqDTO);

    /**
     * 根据销售订单ID更新销售出库单状态
     *
     * @param saleOrderId 销售订单ID
     * @param status      新状态
     */
    void updateStatusBySaleOrderId(Long saleOrderId, Integer status);

    /**
     * 根据销售订单ID更新销售出库单状态和出库时间
     *
     * @param saleOrderId  销售订单ID
     * @param status       新状态
     * @param outboundTime 出库时间
     */
    void updateStatusAndOutboundTimeBySaleOrderId(Long saleOrderId, Integer status, LocalDateTime outboundTime);
}
