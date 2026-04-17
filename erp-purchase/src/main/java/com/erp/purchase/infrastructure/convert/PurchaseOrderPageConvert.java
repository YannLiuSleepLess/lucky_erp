package com.erp.purchase.infrastructure.convert;

import com.erp.purchase.application.dto.PurchaseOrderItemDTO;
import com.erp.purchase.infrastructure.po.PurchaseOrderPO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 采购订单分页查询转换器
 * 用于将PurchaseOrderPO转换为PurchaseOrderItemDTO
 *
 * @author ERP Team
 */
@Mapper
public interface PurchaseOrderPageConvert {
    PurchaseOrderPageConvert INSTANCE = Mappers.getMapper(PurchaseOrderPageConvert.class);

    /**
     * 将PurchaseOrderPO转换为PurchaseOrderItemDTO
     *
     * @param po 采购订单PO
     * @return 采购订单ItemDTO
     */
    PurchaseOrderItemDTO poToItemDTO(PurchaseOrderPO po);

    /**
     * 将PurchaseOrderPO列表转换为PurchaseOrderItemDTO列表
     *
     * @param poList 采购订单PO列表
     * @return 采购订单ItemDTO列表
     */
    List<PurchaseOrderItemDTO> poListToItemDTOList(List<PurchaseOrderPO> poList);
}
