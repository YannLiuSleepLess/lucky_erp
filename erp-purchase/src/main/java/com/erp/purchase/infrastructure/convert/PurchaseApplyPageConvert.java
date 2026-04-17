package com.erp.purchase.infrastructure.convert;

import com.erp.purchase.application.dto.PurchaseApplyItemDTO;
import com.erp.purchase.infrastructure.po.PurchaseApplyPO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 采购申请分页查询转换器
 * 用于将PurchaseApplyPO转换为PurchaseApplyItemDTO
 *
 * @author ERP Team
 */
@Mapper
public interface PurchaseApplyPageConvert {
    PurchaseApplyPageConvert INSTANCE = Mappers.getMapper(PurchaseApplyPageConvert.class);

    /**
     * 将PurchaseApplyPO转换为PurchaseApplyItemDTO
     *
     * @param po 采购申请PO
     * @return 采购申请ItemDTO
     */
    PurchaseApplyItemDTO poToItemDTO(PurchaseApplyPO po);

    /**
     * 将PurchaseApplyPO列表转换为PurchaseApplyItemDTO列表
     *
     * @param poList 采购申请PO列表
     * @return 采购申请ItemDTO列表
     */
    List<PurchaseApplyItemDTO> poListToItemDTOList(List<PurchaseApplyPO> poList);
}
