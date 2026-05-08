package com.erp.inventory.domain.repository;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.inventory.domain.dto.req.OutboundOrderPageQueryReqDTO;
import com.erp.inventory.domain.entity.OutboundOrder;

import java.util.List;

public interface OutboundOrderRepository {

    OutboundOrder save(OutboundOrder outboundOrder);

    void update(OutboundOrder outboundOrder);

    void deleteById(Long id);

    OutboundOrder findById(Long id);

    List<OutboundOrder> findBySaleOrderId(Long saleOrderId);

    List<OutboundOrder> findByWarehouseId(Long warehouseId);

    List<OutboundOrder> findByStatus(Integer status);

    List<OutboundOrder> findByTenantId(Long tenantId);

    List<OutboundOrder> findAll();

    /**
     * 分页查询出库单
     * 支持多条件组合查询（出库单号、销售订单ID、仓库ID、状态、日期范围）
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 出库单分页数据
     */
    IPage<OutboundOrder> pageQuery(OutboundOrderPageQueryReqDTO queryReqDTO);

    /**
     * CAS更新出库单状态
     *
     * @param id             出库单ID
     * @param expectedStatus 期望的当前状态
     * @param newStatus      新状态
     * @return 影响行数
     */
    int casUpdateStatus(Long id, Integer expectedStatus, Integer newStatus);
}
