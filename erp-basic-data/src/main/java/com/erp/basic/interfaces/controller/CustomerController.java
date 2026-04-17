package com.erp.basic.interfaces.controller;

import com.erp.basic.application.dto.CustomerItemDTO;
import com.erp.basic.application.dto.CustomerReqDTO;
import com.erp.basic.application.dto.CustomerRespDTO;
import com.erp.basic.application.dto.req.CustomerPageQueryReqDTO;
import com.erp.basic.application.service.CustomerAppService;
import com.erp.common.result.PageResult;
import com.erp.common.result.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 客户管理控制器
 * <p>
 * 提供客户的增删改查、状态管理等RESTful API接口。
 * </p>
 */
@Tag(name = "客户管理", description = "客户的增删改查、启用禁用、分页查询等管理接口")
@RestController
@RequestMapping("/customer")
public class CustomerController {

    private final CustomerAppService customerAppService;

    public CustomerController(CustomerAppService customerAppService) {
        this.customerAppService = customerAppService;
    }

    @Operation(summary = "创建客户", description = "新增客户信息，包含客户名称、联系方式、信用等级等")
    @PostMapping
    public R<Void> create(@Valid @RequestBody CustomerReqDTO reqDTO) {
        customerAppService.createCustomer(reqDTO);
        return R.ok();
    }

    @Operation(summary = "更新客户", description = "修改客户基本信息")
    @PutMapping
    public R<Void> update(@Valid @RequestBody CustomerReqDTO reqDTO) {
        customerAppService.updateCustomer(reqDTO);
        return R.ok();
    }

    @Operation(summary = "删除客户", description = "根据客户ID逻辑删除客户")
    @DeleteMapping("/{id}")
    public R<Void> delete(@Parameter(description = "客户ID", required = true) @PathVariable Long id) {
        customerAppService.deleteCustomer(id);
        return R.ok();
    }

    @Operation(summary = "查询客户详情", description = "根据客户ID查询客户详细信息")
    @GetMapping("/{id}")
    public R<CustomerRespDTO> getById(@Parameter(description = "客户ID", required = true) @PathVariable Long id) {
        CustomerRespDTO respDTO = customerAppService.getCustomerById(id);
        return R.ok(respDTO);
    }

    @Operation(summary = "查询所有客户", description = "查询系统中的所有客户列表")
    @GetMapping
    public R<List<CustomerRespDTO>> list() {
        List<CustomerRespDTO> list = customerAppService.getCustomerList();
        return R.ok(list);
    }

    @Operation(summary = "根据状态查询客户", description = "根据客户状态（0-禁用，1-启用）查询客户列表")
    @GetMapping("/status/{status}")
    public R<List<CustomerRespDTO>> getByStatus(@Parameter(description = "客户状态：0-禁用，1-启用", required = true) @PathVariable Integer status) {
        List<CustomerRespDTO> list = customerAppService.getCustomersByStatus(status);
        return R.ok(list);
    }

    @Operation(summary = "启用客户", description = "将指定客户状态设置为启用")
    @PutMapping("/{id}/enable")
    public R<Void> enable(@Parameter(description = "客户ID", required = true) @PathVariable Long id) {
        customerAppService.enableCustomer(id);
        return R.ok();
    }

    @Operation(summary = "禁用客户", description = "将指定客户状态设置为禁用")
    @PutMapping("/{id}/disable")
    public R<Void> disable(@Parameter(description = "客户ID", required = true) @PathVariable Long id) {
        customerAppService.disableCustomer(id);
        return R.ok();
    }

    /**
     * 分页查询客户
     * 支持按客户名称（模糊）、客户编码（模糊）、信用等级、状态进行组合查询
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 客户分页结果
     */
    @Operation(summary = "分页查询客户", description = "支持按客户名称（模糊）、客户编码（模糊）、信用等级、状态进行组合查询")
    @PostMapping("/page")
    public R<PageResult<CustomerItemDTO>> pageQuery(@Valid @RequestBody CustomerPageQueryReqDTO queryReqDTO) {
        return R.ok(customerAppService.pageQuery(queryReqDTO));
    }

    /**
     * 根据关键词模糊查询客户
     * 支持客户名称或客户编码匹配，限制返回20条
     *
     * @param keyword 搜索关键词
     * @return 客户列表
     */
    @Operation(summary = "关键词模糊查询客户", description = "支持客户名称或客户编码模糊匹配，限制返回20条")
    @GetMapping("/query")
    public R<List<CustomerItemDTO>> query(@Parameter(description = "搜索关键词") @RequestParam(value = "keyword", required = false) String keyword) {
        return R.ok(customerAppService.queryCustomersByKeyword(keyword));
    }
}
