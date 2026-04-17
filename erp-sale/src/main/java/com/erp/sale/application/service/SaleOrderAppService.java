package com.erp.sale.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.common.result.PageResult;
import com.erp.common.tenant.TenantContextHolder;
import com.erp.sale.application.assembler.SaleOrderAssembler;
import com.erp.sale.application.dto.req.SaleOrderPageQueryReqDTO;
import com.erp.sale.application.dto.req.SaleOrderReqDTO;
import com.erp.sale.application.dto.resp.SaleOrderItemDTO;
import com.erp.sale.application.dto.resp.SaleOrderRespDTO;
import com.erp.sale.domain.entity.SaleOrder;
import com.erp.sale.domain.repository.SaleOrderRepository;
import com.erp.sale.domain.service.SaleOrderAuditDomainService;
import com.erp.sale.infrastructure.convert.SaleOrderPageConvert;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 销售订单应用服务
 * 负责销售订单的业务流程编排
 *
 * @author ERP Team
 */
@Service
@RequiredArgsConstructor
public class SaleOrderAppService {

    private final SaleOrderRepository saleOrderRepository;
    private final SaleOrderAuditDomainService saleOrderAuditDomainService;

    /**
     * 创建销售订单
     *
     * @param reqDTO 销售订单请求DTO
     * @return 销售订单响应DTO
     */
    @Transactional(rollbackFor = Exception.class)
    public SaleOrderRespDTO createOrder(SaleOrderReqDTO reqDTO) {
        SaleOrder saleOrder = SaleOrderAssembler.INSTANCE.orderDTOToEntityConvert(reqDTO);
        saleOrder.setTenantId(TenantContextHolder.getTenantId());
        SaleOrder savedOrder = saleOrderRepository.save(saleOrder);
        return SaleOrderAssembler.INSTANCE.orderToDTO(savedOrder);
    }

    /**
     * 根据ID查询销售订单
     *
     * @param id 订单ID
     * @return 销售订单响应DTO
     */
    public SaleOrderRespDTO getOrderById(Long id) {
        SaleOrder saleOrder = saleOrderRepository.findById(id);
        return SaleOrderAssembler.INSTANCE.orderToDTO(saleOrder);
    }

    /**
     * 根据客户ID查询销售订单列表
     *
     * @param customerId 客户ID
     * @return 销售订单响应DTO列表
     */
    public List<SaleOrderRespDTO> getOrdersByCustomerId(Long customerId) {
        List<SaleOrder> saleOrders = saleOrderRepository.findByCustomerId(customerId);
        return SaleOrderAssembler.INSTANCE.ordersToDTOs(saleOrders);
    }

    /**
     * 根据状态查询销售订单列表
     *
     * @param status 订单状态
     * @return 销售订单响应DTO列表
     */
    public List<SaleOrderRespDTO> getOrdersByStatus(Integer status) {
        List<SaleOrder> saleOrders = saleOrderRepository.findByStatus(status);
        return SaleOrderAssembler.INSTANCE.ordersToDTOs(saleOrders);
    }

    /**
     * 更新销售订单
     *
     * @param reqDTO 销售订单请求DTO
     * @return 销售订单响应DTO
     */
    @Transactional(rollbackFor = Exception.class)
    public SaleOrderRespDTO updateOrder(SaleOrderReqDTO reqDTO) {
        SaleOrder saleOrder = SaleOrderAssembler.INSTANCE.orderDTOToEntityConvert(reqDTO);
        saleOrder.setTenantId(TenantContextHolder.getTenantId());
        SaleOrder updatedOrder = saleOrderRepository.save(saleOrder);
        return SaleOrderAssembler.INSTANCE.orderToDTO(updatedOrder);
    }

    /**
     * 删除销售订单
     *
     * @param id 订单ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteOrder(Long id) {
        saleOrderRepository.deleteById(id);
    }

    /**
     * 审核销售订单
     *
     * @param id       订单ID
     * @param approved 是否通过审核
     * @return 销售订单响应DTO
     */
    @Transactional(rollbackFor = Exception.class)
    public SaleOrderRespDTO auditOrder(Long id, boolean approved) {
        SaleOrder saleOrder = saleOrderRepository.findById(id);
        saleOrderAuditDomainService.auditOrder(saleOrder, approved);
        SaleOrder updatedOrder = saleOrderRepository.save(saleOrder);
        return SaleOrderAssembler.INSTANCE.orderToDTO(updatedOrder);
    }

    /**
     * 分页查询销售订单
     * <p>支持按订单编号（模糊）、客户ID、状态进行组合查询</p>
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 销售订单分页结果
     */
    @Transactional(readOnly = true)
    public PageResult<SaleOrderItemDTO> pageQuery(SaleOrderPageQueryReqDTO queryReqDTO) {
        // 调用仓储层进行分页查询
        IPage<SaleOrder> saleOrderPage = saleOrderRepository.pageQuery(queryReqDTO);

        // 使用MapStruct转换销售订单列表
        List<SaleOrderItemDTO> itemList = SaleOrderPageConvert.INSTANCE.saleOrderListToItemDTOList(saleOrderPage.getRecords());

        return PageResult.of(
                saleOrderPage.getTotal(),
                saleOrderPage.getPages(),
                (int) saleOrderPage.getCurrent(),
                (int) saleOrderPage.getSize(),
                itemList
        );
    }
}
