package com.erp.basic.domain.repository;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.basic.application.dto.req.CustomerPageQueryReqDTO;
import com.erp.basic.domain.entity.Customer;

import java.util.List;

public interface CustomerRepository {

    void save(Customer customer);

    void update(Customer customer);

    void deleteById(Long id);

    Customer findById(Long id);

    List<Customer> findByStatus(Integer status);

    List<Customer> findByTenantId(Long tenantId);

    List<Customer> findAll();

    /**
     * 分页查询客户
     * 支持多条件组合查询（客户名称、信用等级、状态）
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 客户分页数据
     */
    IPage<Customer> pageQuery(CustomerPageQueryReqDTO queryReqDTO);

    /**
     * 根据关键词模糊查询客户（支持编码和名称）
     *
     * @param keyword 查询关键词
     * @return 客户列表
     */
    List<Customer> findByKeyword(String keyword);
}
