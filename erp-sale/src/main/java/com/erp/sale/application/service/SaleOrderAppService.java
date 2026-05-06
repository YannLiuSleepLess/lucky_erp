package com.erp.sale.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.common.exception.BusinessException;
import com.erp.common.mq.EventMessagePublisher;
import com.erp.common.mq.RabbitMQConstants;
import com.erp.common.result.PageResult;
import com.erp.common.tenant.TenantContextHolder;
import com.erp.common.utils.BusinessNoGenerator;
import com.erp.sale.application.assembler.SaleOrderAssembler;
import com.erp.sale.application.assembler.SaleOrderPageConvert;
import com.erp.sale.constant.SaleOrderStatusConstant;
import com.erp.sale.constant.StockOutStatusConstant;
import com.erp.sale.domain.dto.MaterialInfoDTO;
import com.erp.sale.domain.dto.req.SaleOrderPageQueryReqDTO;
import com.erp.sale.domain.dto.req.SaleOrderReqDTO;
import com.erp.sale.domain.dto.resp.SaleOrderItemDTO;
import com.erp.sale.domain.dto.resp.SaleOrderItemRespDTO;
import com.erp.sale.domain.dto.resp.SaleOrderRespDTO;
import com.erp.sale.domain.entity.SaleOrder;
import com.erp.sale.domain.entity.SaleOrderItem;
import com.erp.sale.domain.entity.StockOut;
import com.erp.sale.domain.entity.StockOutItem;
import com.erp.sale.domain.entity.valueobject.SaleOrderInfo;
import com.erp.sale.domain.entity.valueobject.StockOutInfo;
import com.erp.sale.domain.event.SaleOrderApprovedEvent;
import com.erp.sale.domain.repository.BasicDataRepository;
import com.erp.sale.domain.repository.SaleOrderRepository;
import com.erp.sale.domain.repository.StockOutRepository;
import com.erp.sale.domain.service.SaleOrderAuditDomainService;
import com.erp.sale.exception.SaleErrorCodeEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 销售订单应用服务
 * 负责销售订单的业务流程编排
 *
 * @author ERP Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SaleOrderAppService {

    private final SaleOrderRepository saleOrderRepository;
    private final SaleOrderAuditDomainService saleOrderAuditDomainService;
    private final StockOutRepository stockOutRepository;
    private final BasicDataRepository basicDataRepository;
    private final EventMessagePublisher eventMessagePublisher;
    private final BusinessNoGenerator businessNoGenerator;

    /**
     * 创建销售订单
     *
     * @param reqDTO 销售订单请求DTO
     * @return 销售订单响应DTO
     */
    @Transactional(rollbackFor = Exception.class)
    public SaleOrderRespDTO createOrder(SaleOrderReqDTO reqDTO) {
        // 转换DTO为实体（纯数据映射）
        SaleOrder saleOrder = SaleOrderAssembler.INSTANCE.orderDTOToEntityConvert(reqDTO);

        // 业务逻辑：设置租户ID、计算小计、状态和总金额
        saleOrder.setTenantId(TenantContextHolder.getTenantId());

        // 业务逻辑：计算订单项的小计金额
        if (saleOrder.getItems() != null) {
            for (var item : saleOrder.getItems()) {
                if (item.getQuantity() != null && item.getUnitPrice() != null) {
                    item.setSubtotal(item.getQuantity().multiply(item.getUnitPrice()));
                }
            }
        }

        var orderInfo = saleOrder.getOrderInfo();
        if (orderInfo != null) {
            // 计算订单总金额
            BigDecimal totalAmount = calculateTotalAmount(saleOrder.getItems());
            // 设置默认销售日期（如果未提供）
            LocalDateTime saleDate = orderInfo.getSaleDate() != null
                    ? orderInfo.getSaleDate()
                    : LocalDateTime.now();
            // 设置初始状态为待审核
            Integer status = SaleOrderStatusConstant.STATUS_PENDING;

            // 重新构建值对象（因为值对象是不可变的）
            var updatedOrderInfo = SaleOrderInfo.builder()
                    .orderNo(orderInfo.getOrderNo())
                    .saleDate(saleDate)
                    .customerId(orderInfo.getCustomerId())
                    .customerName(orderInfo.getCustomerName())
                    .totalAmount(totalAmount)
                    .status(status)
                    .remark(orderInfo.getRemark())
                    .build();
            saleOrder.setOrderInfo(updatedOrderInfo);
        }

        SaleOrder savedOrder = saleOrderRepository.save(saleOrder);
        return SaleOrderAssembler.INSTANCE.orderToDTO(savedOrder);
    }

    /**
     * 计算订单总金额
     * <p>遍历所有订单项，累加各项的小计金额</p>
     *
     * @param items 订单项列表
     * @return 订单总金额
     */
    private BigDecimal calculateTotalAmount(List<SaleOrderItem> items) {
        if (items == null || items.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return items.stream()
                .map(SaleOrderItem::getSubtotal)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 根据ID查询销售订单
     *
     * @param id 订单ID
     * @return 销售订单响应DTO
     */
    public SaleOrderRespDTO getOrderById(Long id) {
        SaleOrder saleOrder = saleOrderRepository.findById(id);
        SaleOrderRespDTO respDTO = SaleOrderAssembler.INSTANCE.orderToDTO(saleOrder);

        // 批量查询物料信息并填充到明细中
        if (respDTO.getItems() != null && !respDTO.getItems().isEmpty()) {
            List<Long> materialIds = respDTO.getItems().stream()
                    .map(SaleOrderItemRespDTO::getMaterialId)
                    .distinct()
                    .collect(Collectors.toList());

            try {
                Map<String, MaterialInfoDTO> materialMap =
                        basicDataRepository.batchQueryMaterials(materialIds);

                if (materialMap != null) {
                    // 填充物料信息
                    for (SaleOrderItemRespDTO itemDTO : respDTO.getItems()) {
                        String materialIdStr = String.valueOf(itemDTO.getMaterialId());
                        MaterialInfoDTO material = materialMap.get(materialIdStr);
                        if (material != null) {
                            itemDTO.setMaterialCode(material.getMaterialCode());
                            itemDTO.setMaterialName(material.getMaterialName());
                            itemDTO.setSpecification(material.getSpec());
                            itemDTO.setUnit(material.getUnit());
                        }
                    }
                }
            } catch (RuntimeException e) {
                log.warn("批量查询物料信息失败，订单ID: {}", id, e);
            }
        }

        return respDTO;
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
        // 验证ID是否存在
        if (reqDTO.getId() == null) {
            throw new BusinessException(SaleErrorCodeEnum.SALE_ORDER_ID_REQUIRED);
        }

        // 验证订单是否存在
        SaleOrder existingOrder = saleOrderRepository.findById(reqDTO.getId());
        if (existingOrder == null) {
            throw new BusinessException(SaleErrorCodeEnum.SALE_ORDER_NOT_FOUND);
        }

        // 检查订单状态，只有待审核状态的订单才能被修改
        Integer currentStatus = existingOrder.getOrderInfo().getStatus();
        if (currentStatus != SaleOrderStatusConstant.STATUS_PENDING) {
            throw new BusinessException(SaleErrorCodeEnum.SALE_ORDER_STATUS_INVALID_FOR_UPDATE);
        }

        SaleOrder saleOrder = SaleOrderAssembler.INSTANCE.orderDTOToEntityConvert(reqDTO);
        // 保持原有状态不变
        var originalInfo = saleOrder.getOrderInfo();
        var updatedOrderInfo = SaleOrderInfo.builder()
                .orderNo(originalInfo.getOrderNo())
                .saleDate(originalInfo.getSaleDate())
                .customerId(originalInfo.getCustomerId())
                .customerName(originalInfo.getCustomerName())
                .totalAmount(originalInfo.getTotalAmount())
                .status(currentStatus) // 保持原状态
                .remark(originalInfo.getRemark())
                .build();
        saleOrder.setTenantId(TenantContextHolder.getTenantId());
        // 设置更新后的值对象
        saleOrder.setOrderInfo(updatedOrderInfo);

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
     * 审核通过销售订单
     *
     * @param id          订单ID
     * @param warehouseId 出库仓库ID
     * @return 销售订单响应DTO
     */
    @Transactional(rollbackFor = Exception.class)
    public SaleOrderRespDTO approveOrder(Long id, Long warehouseId) {
        SaleOrder saleOrder = saleOrderRepository.findById(id);
        saleOrderAuditDomainService.approveOrder(saleOrder);
        SaleOrder updatedOrder = saleOrderRepository.save(saleOrder);

        // 审核通过后，自动生成销售出库单
        StockOut stockOut = createStockOutFromSaleOrder(updatedOrder, warehouseId);

        // 发布销售订单审核通过事件到本地消息表（Outbox Pattern）
        publishSaleOrderApprovedEvent(updatedOrder, stockOut);

        return SaleOrderAssembler.INSTANCE.orderToDTO(updatedOrder);
    }

    /**
     * 审核拒绝销售订单
     *
     * @param id 订单ID
     * @return 销售订单响应DTO
     */
    @Transactional(rollbackFor = Exception.class)
    public SaleOrderRespDTO rejectOrder(Long id) {
        SaleOrder saleOrder = saleOrderRepository.findById(id);
        saleOrderAuditDomainService.rejectOrder(saleOrder);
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

    /**
     * 发布销售订单审核通过事件
     *
     * @param saleOrder 销售订单
     * @param stockOut  销售出库单
     */
    private void publishSaleOrderApprovedEvent(SaleOrder saleOrder, StockOut stockOut) {
        List<SaleOrderItem> items = saleOrder.getItems();
        if (items == null || items.isEmpty()) {
            log.warn("销售订单审核通过但无明细项，orderId={}", saleOrder.getId());
            items = new ArrayList<>();
        }

        // 构建事件明细项
        List<SaleOrderApprovedEvent.OrderItem> eventItems = items.stream()
                .map(item -> new SaleOrderApprovedEvent.OrderItem(
                        item.getMaterialId(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getSubtotal()
                ))
                .collect(Collectors.toList());

        // 如果出库单创建失败，使用默认值
        Long warehouseId = null;
        String warehouseName = null;
        if (stockOut != null && stockOut.getStockOutInfo() != null) {
            warehouseId = stockOut.getStockOutInfo().getWarehouseId();
            warehouseName = stockOut.getStockOutInfo().getWarehouseName();
        } else {
            log.warn("出库单创建失败，使用默认仓库信息: orderId={}", saleOrder.getId());
        }

        SaleOrderApprovedEvent event = new SaleOrderApprovedEvent(
                saleOrder.getId(),
                saleOrder.getOrderInfo().getOrderNo(),
                saleOrder.getOrderInfo().getCustomerId(),
                saleOrder.getOrderInfo().getCustomerName(),
                saleOrder.getOrderInfo().getTotalAmount(),
                warehouseId,
                warehouseName,
                eventItems
        );
        // 设置租户ID（继承自BaseDomainEvent）
        event.setTenantId(saleOrder.getTenantId());

        // 使用 Outbox Pattern 保存到本地消息表，由定时任务异步发送到 MQ
        eventMessagePublisher.publish(event, RabbitMQConstants.SALE_ORDER_APPROVED_ROUTING_KEY);
        log.info("销售订单审核通过事件已保存到本地消息表: orderId={}, orderNo={}",
                saleOrder.getId(), saleOrder.getOrderInfo().getOrderNo());
    }

    /**
     * 根据销售订单创建销售出库单
     * <p>销售订单审核通过后，自动生成待出库状态的销售出库单</p>
     *
     * @param saleOrder   销售订单
     * @param warehouseId 出库仓库ID
     * @return 创建的销售出库单
     */
    private StockOut createStockOutFromSaleOrder(SaleOrder saleOrder, Long warehouseId) {
        try {
            // 生成销售出库单号
            String stockOutNo = businessNoGenerator.generateStockOutNo();

            // 从销售订单中获取冗余字段数据
            String customerName = saleOrder.getOrderInfo().getCustomerName();
            String orderNo = saleOrder.getOrderInfo().getOrderNo();

            // 如果客户名称为空，通过领域服务查询基础数据
            if (customerName == null || customerName.isEmpty()) {
                customerName = basicDataRepository.getCustomerName(saleOrder.getOrderInfo().getCustomerId());
            }

            // 通过仓库ID查询仓库名称
            String warehouseName = basicDataRepository.getWarehouseName(warehouseId);
            if (warehouseName == null || warehouseName.isEmpty()) {
                warehouseName = "未知仓库";
                log.warn("未找到仓库信息，warehouseId={}", warehouseId);
            }

            // 构建出库单信息值对象（状态：待出库）
            com.erp.sale.domain.entity.valueobject.StockOutInfo stockOutInfo =
                    StockOutInfo.builder()
                            .stockOutNo(stockOutNo)
                            .stockOutDate(null) // 出库日期留空，待实际出库时填入
                            .customerId(saleOrder.getOrderInfo().getCustomerId())
                            .customerName(customerName)
                            .saleOrderId(saleOrder.getId())
                            .orderNo(orderNo)
                            .warehouseId(warehouseId)
                            .warehouseName(warehouseName)
                            .status(StockOutStatusConstant.STATUS_PENDING) // 待出库状态
                            .totalAmount(saleOrder.getOrderInfo().getTotalAmount())
                            .remark("由销售订单" + orderNo + "自动生成")
                            .build();

            // 创建出库单聚合根
            StockOut stockOut = new StockOut();
            stockOut.setTenantId(saleOrder.getTenantId());
            stockOut.setStockOutInfo(stockOutInfo);

            // 添加出库明细
            List<SaleOrderItem> orderItems = saleOrder.getItems();
            if (orderItems != null && !orderItems.isEmpty()) {
                List<StockOutItem> stockOutItems = orderItems.stream()
                        .map(orderItem -> {
                            StockOutItem stockOutItem = new StockOutItem();
                            stockOutItem.setMaterialId(orderItem.getMaterialId());
                            stockOutItem.setStockOutQuantity(orderItem.getQuantity());
                            stockOutItem.setUnitPrice(orderItem.getUnitPrice());
                            stockOutItem.setSubtotal(orderItem.getSubtotal());
                            stockOutItem.setBatchNo(null); // batchNo - 出库时确定
                            stockOutItem.setLocationNo(null);  // locationNo - 出库时确定
                            return stockOutItem;
                        })
                        .collect(Collectors.toList());
                stockOut.setItems(stockOutItems);
            }

            // 保存出库单
            StockOut savedStockOut = stockOutRepository.save(stockOut);
            log.info("销售订单审核通过，自动生成销售出库单: stockOutNo={}, saleOrderId={}, warehouseId={}",
                    stockOutNo, saleOrder.getId(), warehouseId);
            return savedStockOut;
        } catch (RuntimeException e) {
            log.error("创建销售出库单失败，saleOrderId={}", saleOrder.getId(), e);
            // 不抛出异常，避免影响销售订单审核流程
            // 可以通过定时任务补偿创建失败的出库单
            return null;
        }
    }

    /**
     * 完成销售订单
     * <p>将销售订单状态更新为已完成</p>
     *
     * @param id 销售订单ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void completeOrder(Long id) {
        SaleOrder saleOrder = saleOrderRepository.findById(id);
        if (saleOrder == null) {
            log.warn("销售订单不存在，id={}", id);
            return;
        }

        // 检查订单状态是否为已审核，只有已审核的订单才能标记为完成
        Integer currentStatus = saleOrder.getOrderInfo().getStatus();
        if (currentStatus == null || currentStatus != SaleOrderStatusConstant.STATUS_AUDITED) {
            log.warn("销售订单当前状态不是已审核，无法标记为完成。订单ID: {}, 当前状态: {}", id, currentStatus);
            return;
        }

        // 将订单状态更新为已完成
        saleOrder.complete();
        saleOrderRepository.save(saleOrder);
        log.info("收款完成，销售订单状态已更新为已完成。订单ID: {}, 订单号: {}",
                id, saleOrder.getOrderInfo().getOrderNo());
    }
}