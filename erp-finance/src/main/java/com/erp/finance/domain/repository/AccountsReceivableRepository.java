package com.erp.finance.domain.repository;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.finance.domain.dto.req.AccountsReceivablePageQueryReqDTO;
import com.erp.finance.domain.entity.AccountsReceivable;
import com.erp.finance.domain.entity.valueObject.AccountsReceivableStatistics;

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

    /**
     * 根据ID列表批量查询应收账款
     *
     * @param ids      应收账款ID列表
     * @param tenantId 租户ID
     * @return 应收账款列表
     */
    List<AccountsReceivable> findByIds(List<Long> ids, Long tenantId);

    /**
     * 统计应收总额（所有应收账款的总和）
     *
     * @param tenantId 租户ID
     * @return 应收总额
     */
    java.math.BigDecimal sumReceivableAmount(Long tenantId);

    /**
     * 统计本月新增应收总额（本月创建的应收账款总和）
     *
     * @param tenantId  租户ID
     * @param startDate 月开始日期
     * @param endDate   月结束日期
     * @return 本月新增应收总额
     */
    java.math.BigDecimal sumMonthlyNewReceivableAmount(Long tenantId, java.util.Date startDate, java.util.Date endDate);

    /**
     * 统计已收总额（所有已收款金额的总和）
     *
     * @param tenantId 租户ID
     * @return 已收总额
     */
    java.math.BigDecimal sumCollectedAmount(Long tenantId);

    /**
     * 统计未收总额（所有未收款金额的总和）
     *
     * @param tenantId 租户ID
     * @return 未收总额
     */
    java.math.BigDecimal sumUncollectedAmount(Long tenantId);

    /**
     * 统计逾期总额（到期日期已过且未完全收款的金额总和）
     *
     * @param tenantId    租户ID
     * @param currentDate 当前日期
     * @return 逾期总额
     */
    java.math.BigDecimal sumOverdueAmount(Long tenantId, java.util.Date currentDate);

    /**
     * 获取应收账款统计数据（单次SQL聚合查询）
     * <p>返回领域层的统计结果对象，而非基础设施层的PO</p>
     *
     * @param tenantId    租户ID
     * @param startDate   本月开始日期
     * @param endDate     本月结束日期
     * @param currentDate 当前日期
     * @return 统计结果（包含应收总额、本月新增、已收总额、未收总额、逾期总额）
     */
    AccountsReceivableStatistics getStatistics(Long tenantId, java.util.Date startDate, java.util.Date endDate, java.util.Date currentDate);
}