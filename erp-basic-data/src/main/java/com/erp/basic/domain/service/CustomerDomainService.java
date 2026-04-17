package com.erp.basic.domain.service;

import com.erp.basic.domain.entity.Customer;

/**
 * 客户领域服务接口
 * 负责客户相关的核心业务逻辑
 *
 * @author ERP Team
 */
public interface CustomerDomainService {

    /**
     * 创建客户
     *
     * @param customer 客户实体
     */
    void createCustomer(Customer customer);

    /**
     * 更新客户
     *
     * @param customer 客户实体
     */
    void updateCustomer(Customer customer);

    /**
     * 删除客户
     *
     * @param customerId 客户ID
     */
    void deleteCustomer(Long customerId);

    /**
     * 根据ID获取客户
     *
     * @param customerId 客户ID
     * @return 客户实体
     */
    Customer getCustomerById(Long customerId);

    /**
     * 评估客户信用等级
     *
     * @param customerId 客户ID
     */
    void evaluateCreditLevel(Long customerId);

    /**
     * 验证客户是否有效
     *
     * @param customerId 客户ID
     * @return 是否有效
     */
    boolean isCustomerValid(Long customerId);
}
