package com.erp.finance.domain.repository;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.finance.application.dto.req.AccountsReceivablePageQueryReqDTO;
import com.erp.finance.domain.entity.AccountsReceivable;

import java.util.Date;
import java.util.List;

/**
 * 应收账款仓储接口
 * <p>定义应收账款的数据访问操作，包括保存、更新、查询等方法</p>
 *
 * @author ERP System
 * @since 1.0
 */
public interface AccountsReceivableRepository {
    /**
     * 保存应收账款
     *
     * @param accountsReceivable 应收账款
     * @return 保存后的应收账款
     */
    AccountsReceivable save(AccountsReceivable accountsReceivable);

    /**
     * 更新应收账款
     *
     * @param accountsReceivable 应收账款
     * @return 更新后的应收账款
     */
    AccountsReceivable update(AccountsReceivable accountsReceivable);

    /**
     * 根据ID查询应收账款
     *
     * @param id 应收账款ID
     * @return 应收账款
     */
    AccountsReceivable findById(Long id);

    /**
     * 根据销售订单ID查询应收账款
     *
     * @param saleOrderId 销售订单ID
     * @param tenantId    租户ID
     * @return 应收账款
     */
    AccountsReceivable findBySaleOrderId(Long saleOrderId, Long tenantId);

    /**
     * 根据客户ID查询应收账款
     *
     * @param customerId 客户ID
     * @param tenantId   租户ID
     * @return 应收账款列表
     */
    List<AccountsReceivable> findByCustomerId(Long customerId, Long tenantId);

    /**
     * 根据到期日期查询应收账款
     *
     * @param dueDate  到期日期
     * @param tenantId 租户ID
     * @return 应收账款列表
     */
    List<AccountsReceivable> findByDueDate(Date dueDate, Long tenantId);

    /**
     * 根据租户ID查询应收账款
     *
     * @param tenantId 租户ID
     * @return 应收账款列表
     */
    List<AccountsReceivable> findByTenantId(Long tenantId);

    /**
     * 分页查询应收账款
     * <p>支持多条件组合查询（应收账款编号、客户ID、销售订单ID、状态）</p>
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 应收账款分页数据
     */
    IPage<AccountsReceivable> pageQuery(AccountsReceivablePageQueryReqDTO queryReqDTO);
}