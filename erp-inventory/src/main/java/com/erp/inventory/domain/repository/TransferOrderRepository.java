package com.erp.inventory.domain.repository;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.inventory.domain.dto.req.TransferOrderPageQueryReqDTO;
import com.erp.inventory.domain.entity.TransferOrder;

import java.util.List;

public interface TransferOrderRepository {

    TransferOrder save(TransferOrder transferOrder);

    void update(TransferOrder transferOrder);

    void deleteById(Long id);

    TransferOrder findById(Long id);

    List<TransferOrder> findBySourceWarehouseId(Long sourceWarehouseId);

    List<TransferOrder> findByTargetWarehouseId(Long targetWarehouseId);

    List<TransferOrder> findByStatus(Integer status);

    List<TransferOrder> findByTenantId(Long tenantId);

    List<TransferOrder> findAll();

    /**
     * 分页查询调拨单
     * 支持多条件组合查询（调拨单号、源仓库ID、目标仓库ID、状态、日期范围）
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 调拨单分页数据
     */
    IPage<TransferOrder> pageQuery(TransferOrderPageQueryReqDTO queryReqDTO);

    /**
     * CAS更新调拨单状态
     *
     * @param id             调拨单ID
     * @param expectedStatus 期望的当前状态
     * @param newStatus      新状态
     * @return 影响行数
     */
    int casUpdateStatus(Long id, Integer expectedStatus, Integer newStatus);
}
