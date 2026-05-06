package com.erp.basic.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.basic.domain.dto.req.CustomerPageQueryReqDTO;
import com.erp.basic.domain.entity.Customer;
import com.erp.basic.domain.repository.CustomerRepository;
import com.erp.basic.infrastructure.convert.CustomerPoConvert;
import com.erp.basic.infrastructure.mapper.CustomerMapper;
import com.erp.basic.infrastructure.po.CustomerPO;
import com.erp.common.tenant.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 客户仓储实现
 * <p>基于MyBatis-Plus实现客户数据的持久化操作</p>
 */
@Repository
@RequiredArgsConstructor
public class CustomerDBRepository implements CustomerRepository {

    private final CustomerMapper customerMapper;

    @Override
    public void save(Customer customer) {
        CustomerPO customerPO = CustomerPoConvert.INSTANCE.customerToPO(customer);
        customerMapper.insert(customerPO);
    }

    @Override
    public void update(Customer customer) {
        CustomerPO customerPO = CustomerPoConvert.INSTANCE.customerToPO(customer);
        customerMapper.updateById(customerPO);
    }

    @Override
    public void deleteById(Long id) {
        customerMapper.deleteById(id);
    }

    @Override
    public Customer findById(Long id) {
        LambdaQueryWrapper<CustomerPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CustomerPO::getId, id);
        wrapper.eq(CustomerPO::getTenantId, TenantContextHolder.getTenantId());
        CustomerPO customerPO = customerMapper.selectOne(wrapper);
        if (customerPO == null) {
            return null;
        }
        return CustomerPoConvert.INSTANCE.customerPOToEntity(customerPO);
    }

    @Override
    public List<Customer> findByStatus(Integer status) {
        LambdaQueryWrapper<CustomerPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CustomerPO::getStatus, status);
        wrapper.eq(CustomerPO::getTenantId, TenantContextHolder.getTenantId());
        List<CustomerPO> poList = customerMapper.selectList(wrapper);
        return poList.stream()
                .map(CustomerPoConvert.INSTANCE::customerPOToEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<Customer> findByTenantId(Long tenantId) {
        LambdaQueryWrapper<CustomerPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CustomerPO::getTenantId, tenantId);
        List<CustomerPO> poList = customerMapper.selectList(wrapper);
        return poList.stream()
                .map(CustomerPoConvert.INSTANCE::customerPOToEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<Customer> findAll() {
        LambdaQueryWrapper<CustomerPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CustomerPO::getTenantId, TenantContextHolder.getTenantId());
        List<CustomerPO> poList = customerMapper.selectList(wrapper);
        return poList.stream()
                .map(CustomerPoConvert.INSTANCE::customerPOToEntity)
                .collect(Collectors.toList());
    }

    @Override
    public IPage<Customer> pageQuery(CustomerPageQueryReqDTO queryReqDTO) {
        // 创建分页对象
        Page<CustomerPO> page = new Page<>(queryReqDTO.getPageNum(), queryReqDTO.getPageSize());

        // 构建查询条件
        LambdaQueryWrapper<CustomerPO> wrapper = new LambdaQueryWrapper<>();

        // 客户名称模糊查询
        if (StringUtils.hasText(queryReqDTO.getCustomerName())) {
            wrapper.like(CustomerPO::getCustomerName, queryReqDTO.getCustomerName());
        }

        // 客户编码模糊查询
        if (StringUtils.hasText(queryReqDTO.getCustomerCode())) {
            wrapper.like(CustomerPO::getCustomerCode, queryReqDTO.getCustomerCode());
        }

        // 信用等级精确匹配
        if (StringUtils.hasText(queryReqDTO.getCreditRating())) {
            wrapper.eq(CustomerPO::getCreditRating, queryReqDTO.getCreditRating());
        }

        // 状态精确匹配
        if (queryReqDTO.getStatus() != null) {
            wrapper.eq(CustomerPO::getStatus, queryReqDTO.getStatus());
        }

        // 租户隔离
        wrapper.eq(CustomerPO::getTenantId, TenantContextHolder.getTenantId());

        // 应用排序
        applySorting(wrapper, queryReqDTO.getOrderBy(), queryReqDTO.getOrderDirection());

        // 执行分页查询
        IPage<CustomerPO> poPage = customerMapper.selectPage(page, wrapper);

        // 转换为领域实体分页对象
        Page<Customer> customerPage = new Page<>(poPage.getCurrent(), poPage.getSize(), poPage.getTotal());
        List<Customer> customerList = poPage.getRecords().stream()
                .map(CustomerPoConvert.INSTANCE::customerPOToEntity)
                .collect(Collectors.toList());
        customerPage.setRecords(customerList);

        return customerPage;
    }

    /**
     * 应用排序条件
     *
     * @param wrapper        查询包装器
     * @param orderBy        排序字段
     * @param orderDirection 排序方向
     */
    private void applySorting(LambdaQueryWrapper<CustomerPO> wrapper, String orderBy, String orderDirection) {
        // 默认按创建时间倒序
        if (!StringUtils.hasText(orderBy)) {
            orderBy = "createTime";
        }
        if (!StringUtils.hasText(orderDirection)) {
            orderDirection = "DESC";
        }

        // 根据排序字段应用排序
        boolean isAsc = "ASC".equalsIgnoreCase(orderDirection);
        switch (orderBy) {
            case "createTime":
                if (isAsc) {
                    wrapper.orderByAsc(CustomerPO::getCreateTime);
                } else {
                    wrapper.orderByDesc(CustomerPO::getCreateTime);
                }
                break;
            case "updateTime":
                if (isAsc) {
                    wrapper.orderByAsc(CustomerPO::getUpdateTime);
                } else {
                    wrapper.orderByDesc(CustomerPO::getUpdateTime);
                }
                break;
            case "customerName":
                if (isAsc) {
                    wrapper.orderByAsc(CustomerPO::getCustomerName);
                } else {
                    wrapper.orderByDesc(CustomerPO::getCustomerName);
                }
                break;
            case "creditRating":
                if (isAsc) {
                    wrapper.orderByAsc(CustomerPO::getCreditRating);
                } else {
                    wrapper.orderByDesc(CustomerPO::getCreditRating);
                }
                break;
            default:
                // 未知字段，默认按创建时间倒序
                wrapper.orderByDesc(CustomerPO::getCreateTime);
                break;
        }
    }

    @Override
    public List<Customer> findByKeyword(String keyword) {
        LambdaQueryWrapper<CustomerPO> wrapper = new LambdaQueryWrapper<>();

        // 如果有关键词，进行模糊查询（客户名称或客户编码）
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(CustomerPO::getCustomerName, keyword)
                    .or()
                    .like(CustomerPO::getCustomerCode, keyword));
        }

        // 租户隔离
        wrapper.eq(CustomerPO::getTenantId, TenantContextHolder.getTenantId());

        // 按创建时间倒序，限制返回20条
        wrapper.orderByDesc(CustomerPO::getCreateTime);
        wrapper.last("LIMIT 20");

        List<CustomerPO> poList = customerMapper.selectList(wrapper);
        return poList.stream()
                .map(CustomerPoConvert.INSTANCE::customerPOToEntity)
                .collect(Collectors.toList());
    }
}
