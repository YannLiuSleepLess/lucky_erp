package com.erp.basic.domain.service.impl;

import com.erp.basic.domain.entity.Customer;
import com.erp.basic.domain.entity.valueobject.CustomerInfo;
import com.erp.basic.domain.repository.CustomerRepository;
import com.erp.basic.domain.service.CustomerDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Random;

/**
 * 客户领域服务实现
 * 领域服务：协调多个聚合根或处理跨聚合的业务逻辑
 *
 * @author ERP Team
 */
@Service
@RequiredArgsConstructor
public class CustomerDomainServiceImpl implements CustomerDomainService {

    private final CustomerRepository customerRepository;

    @Override
    public void createCustomer(Customer customer) {
        // 领域服务负责协调创建客户和评估信用等级的业务流程
        customerRepository.save(customer);
        evaluateCreditLevel(customer.getId());
    }

    @Override
    public void updateCustomer(Customer customer) {
        customerRepository.save(customer);
    }

    @Override
    public void deleteCustomer(Long customerId) {
        customerRepository.deleteById(customerId);
    }

    @Override
    public Customer getCustomerById(Long customerId) {
        return customerRepository.findById(customerId);
    }

    @Override
    public void evaluateCreditLevel(Long customerId) {
        Customer customer = customerRepository.findById(customerId);
        if (customer != null) {
            String creditRating = calculateCreditLevel(customer);
            // 创建新的 CustomerInfo 对象，因为 CustomerInfo 是不可变的
            CustomerInfo newCustomerInfo = new CustomerInfo(
                    customer.getCustomerInfo().getCustomerName(),
                    customer.getCustomerInfo().getCustomerCode(),
                    customer.getCustomerInfo().getIndustry(),
                    customer.getCustomerInfo().getSettlementMethod(),
                    customer.getCustomerInfo().getReconciliationCycle(),
                    customer.getCustomerInfo().getContactPerson(),
                    customer.getCustomerInfo().getContactPhone(),
                    customer.getCustomerInfo().getAddress(),
                    customer.getCustomerInfo().getRemark(),
                    creditRating,
                    customer.getCustomerInfo().getUnifiedSocialCreditCode()
            );
            customer.updateInfo(newCustomerInfo);
            customerRepository.save(customer);
        }
    }

    @Override
    public boolean isCustomerValid(Long customerId) {
        Customer customer = customerRepository.findById(customerId);
        return customer != null;
    }

    /**
     * 计算信用等级
     * TODO: 应该基于实际业务规则（如交易历史、付款记录等）来计算
     *
     * @param customer 客户实体
     * @return 信用等级(A/B/C/D)
     */
    private String calculateCreditLevel(Customer customer) {
        String[] levels = {"A", "B", "C", "D"};
        Random random = new Random();
        return levels[random.nextInt(levels.length)];
    }
}
