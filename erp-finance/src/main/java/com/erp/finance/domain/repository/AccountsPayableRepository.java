package com.erp.finance.domain.repository;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.finance.domain.dto.req.AccountsPayablePageQueryReqDTO;
import com.erp.finance.domain.entity.AccountsPayable;

import java.util.Date;
import java.util.List;

/**
 * 应付账款仓储接口
 * <p>定义应付账款的数据访问操作，包括保存、更新、查询等方法</p>
 *
 * @author ERP System
 * @since 1.0
 */
public interface AccountsPayableRepository {
    /**
     * 保存应付账款
     *
     * @param accountsPayable 应付账款
     * @return 保存后的应付账款
     */
    AccountsPayable save(AccountsPayable accountsPayable);

    /**
     * 更新应付账款
     *
     * @param accountsPayable 应付账款
     * @return 更新后的应付账款
     */
    AccountsPayable update(AccountsPayable accountsPayable);

    /**
     * 根据ID查询应付账款
     *
     * @param id 应付账款ID
     * @return 应付账款
     */
    AccountsPayable findById(Long id);

    /**
     * 根据采购订单ID查询应付账款
     *
     * @param purchaseOrderId 采购订单ID
     * @param tenantId        租户ID
     * @return 应付账款
     */
    AccountsPayable findByPurchaseOrderId(Long purchaseOrderId, Long tenantId);

    /**
     * 根据供应商ID查询应付账款
     *
     * @param supplierId 供应商ID
     * @param tenantId   租户ID
     * @return 应付账款列表
     */
    List<AccountsPayable> findBySupplierId(Long supplierId, Long tenantId);

    /**
     * 根据到期日期查询应付账款
     *
     * @param dueDate  到期日期
     * @param tenantId 租户ID
     * @return 应付账款列表
     */
    List<AccountsPayable> findByDueDate(Date dueDate, Long tenantId);

    /**
     * 根据租户ID查询应付账款
     *
     * @param tenantId 租户ID
     * @return 应付账款列表
     */
    List<AccountsPayable> findByTenantId(Long tenantId);

    /**
     * 分页查询应付账款
     * <p>支持多条件组合查询（应付账款编号、供应商ID、采购订单ID、状态）</p>
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 应付账款分页数据
     */
    IPage<AccountsPayable> pageQuery(AccountsPayablePageQueryReqDTO queryReqDTO);

    /**
     * 根据ID列表批量查询应付账款
     *
     * @param ids      应付账款ID列表
     * @param tenantId 租户ID
     * @return 应付账款列表
     */
    List<AccountsPayable> findByIds(List<Long> ids, Long tenantId);

    /**
     * 获取应付账款统计数据（单次SQL聚合查询）
     * <p>返回领域层的统计结果对象，而非基础设施层的PO</p>
     *
     * @param tenantId    租户ID
     * @param startDate   本月开始日期
     * @param endDate     本月结束日期
     * @param currentDate 当前日期
     * @return 统计结果（包含应付总额、本月新增、已付总额、未付总额、逾期总额）
     */
    com.erp.finance.domain.entity.valueObject.AccountsPayableStatistics getStatistics(Long tenantId, java.util.Date startDate, java.util.Date endDate, java.util.Date currentDate);
}