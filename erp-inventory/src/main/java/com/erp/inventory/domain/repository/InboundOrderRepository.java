package com.erp.inventory.domain.repository;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.inventory.domain.dto.req.InboundOrderPageQueryReqDTO;
import com.erp.inventory.domain.entity.InboundOrder;

import java.util.List;

public interface InboundOrderRepository {

    InboundOrder save(InboundOrder inboundOrder);

    void update(InboundOrder inboundOrder);

    void deleteById(Long id);

    InboundOrder findById(Long id);

    List<InboundOrder> findByPurchaseOrderId(Long purchaseOrderId);

    List<InboundOrder> findByWarehouseId(Long warehouseId);

    List<InboundOrder> findByStatus(Integer status);

    List<InboundOrder> findByTenantId(Long tenantId);

    List<InboundOrder> findAll();

    /**
     * 分页查询入库单
     * 支持多条件组合查询（入库单号、采购订单ID、仓库ID、状态、日期范围）
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 入库单分页数据
     */
    IPage<InboundOrder> pageQuery(InboundOrderPageQueryReqDTO queryReqDTO);

    /**
     * CAS更新入库单状态
     *
     * @param id             入库单ID
     * @param expectedStatus 期望的当前状态
     * @param newStatus      新状态
     * @return 影响行数
     */
    int casUpdateStatus(Long id, Integer expectedStatus, Integer newStatus);
}
