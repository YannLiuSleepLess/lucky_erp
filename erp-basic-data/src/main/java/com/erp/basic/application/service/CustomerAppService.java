package com.erp.basic.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.basic.application.assembler.CustomerConvert;
import com.erp.basic.application.assembler.CustomerPageConvert;
import com.erp.basic.application.dto.CustomerItemDTO;
import com.erp.basic.application.dto.CustomerReqDTO;
import com.erp.basic.application.dto.CustomerRespDTO;
import com.erp.basic.application.dto.req.CustomerPageQueryReqDTO;
import com.erp.basic.domain.entity.Customer;
import com.erp.basic.domain.entity.valueobject.CustomerInfo;
import com.erp.basic.domain.repository.CustomerRepository;
import com.erp.basic.exception.BasicDataErrorCodeEnum;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 客户应用服务
 * 负责客户相关的业务流程编排
 *
 * @author ERP Team
 */
@Service
@RequiredArgsConstructor
public class CustomerAppService {

    private final CustomerRepository customerRepository;

    /**
     * 创建客户信息
     *
     * @param reqDTO 客户请求数据传输对象
     */
    @Transactional(rollbackFor = Exception.class)
    public void createCustomer(CustomerReqDTO reqDTO) {
        Customer customer = CustomerConvert.INSTANCE.customerReqDTOToEntityConvert(reqDTO);
        customerRepository.save(customer);
    }

    /**
     * 更新客户信息
     *
     * @param reqDTO 客户请求数据传输对象，必须包含ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateCustomer(CustomerReqDTO reqDTO) {
        if (reqDTO.getId() == null) {
            throw new BusinessException(BasicDataErrorCodeEnum.CUSTOMER_ID_REQUIRED);
        }
        Customer existingCustomer = customerRepository.findById(reqDTO.getId());
        if (existingCustomer == null) {
            throw new BusinessException(BasicDataErrorCodeEnum.CUSTOMER_NOT_FOUND);
        }

        CustomerInfo newInfo = new CustomerInfo(
                reqDTO.getCustomerName(),
                reqDTO.getCustomerCode(),
                reqDTO.getIndustry(),
                reqDTO.getSettlementMethod(),
                reqDTO.getReconciliationCycle(),
                reqDTO.getContactPerson(),
                reqDTO.getContactPhone(),
                reqDTO.getAddress(),
                reqDTO.getRemark(),
                reqDTO.getCreditRating(),
                reqDTO.getUnifiedSocialCreditCode()
        );
        existingCustomer.updateInfo(newInfo);
        customerRepository.update(existingCustomer);
    }

    /**
     * 删除客户信息
     *
     * @param id 客户ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteCustomer(Long id) {
        Customer customer = customerRepository.findById(id);
        if (customer == null) {
            throw new BusinessException(BasicDataErrorCodeEnum.CUSTOMER_NOT_FOUND);
        }
        customerRepository.deleteById(id);
    }

    /**
     * 根据ID查询客户信息
     *
     * @param id 客户ID
     * @return 客户响应数据传输对象
     */
    @Transactional(readOnly = true)
    public CustomerRespDTO getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id);
        if (customer == null) {
            throw new BusinessException(BasicDataErrorCodeEnum.CUSTOMER_NOT_FOUND);
        }
        return CustomerConvert.INSTANCE.customerToDTO(customer);
    }

    /**
     * 查询所有客户列表
     *
     * @return 客户响应数据传输对象列表
     */
    @Transactional(readOnly = true)
    public List<CustomerRespDTO> getCustomerList() {
        List<Customer> customers = customerRepository.findAll();
        return customers.stream()
                .map(CustomerConvert.INSTANCE::customerToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 根据状态查询客户列表
     *
     * @param status 客户状态
     * @return 客户响应数据传输对象列表
     */
    @Transactional(readOnly = true)
    public List<CustomerRespDTO> getCustomersByStatus(Integer status) {
        List<Customer> customers = customerRepository.findByStatus(status);
        return customers.stream()
                .map(CustomerConvert.INSTANCE::customerToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 启用客户
     *
     * @param id 客户ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void enableCustomer(Long id) {
        Customer customer = customerRepository.findById(id);
        if (customer == null) {
            throw new BusinessException(BasicDataErrorCodeEnum.CUSTOMER_NOT_FOUND);
        }
        customer.enable();
        customerRepository.update(customer);
    }

    /**
     * 禁用客户
     *
     * @param id 客户ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void disableCustomer(Long id) {
        Customer customer = customerRepository.findById(id);
        if (customer == null) {
            throw new BusinessException(BasicDataErrorCodeEnum.CUSTOMER_NOT_FOUND);
        }
        customer.disable();
        customerRepository.update(customer);
    }

    /**
     * 分页查询客户
     * 支持按客户名称（模糊）、客户编码（模糊）、信用等级、状态进行组合查询
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 客户分页结果
     */
    @Transactional(readOnly = true)
    public PageResult<CustomerItemDTO> pageQuery(CustomerPageQueryReqDTO queryReqDTO) {
        // 调用仓储层进行分页查询
        IPage<Customer> customerPage = customerRepository.pageQuery(queryReqDTO);

        // 使用MapStruct转换客户列表
        List<CustomerItemDTO> itemList = CustomerPageConvert.INSTANCE.customerListToItemDTOList(customerPage.getRecords());

        return PageResult.of(
                customerPage.getTotal(),
                customerPage.getPages(),
                (int) customerPage.getCurrent(),
                (int) customerPage.getSize(),
                itemList
        );
    }

    /**
     * 根据关键词模糊查询客户列表
     * 支持客户名称或客户编码匹配，限制返回20条
     *
     * @param keyword 查询关键词
     * @return 客户项DTO列表
     */
    @Transactional(readOnly = true)
    public List<CustomerItemDTO> queryCustomersByKeyword(String keyword) {
        List<Customer> customers = customerRepository.findByKeyword(keyword);
        return CustomerPageConvert.INSTANCE.customerListToItemDTOList(customers);
    }
}
