package com.erp.purchase.infrastructure.convert;

import com.erp.purchase.domain.entity.PurchaseApply;
import com.erp.purchase.domain.entity.PurchaseApplyItem;
import com.erp.purchase.infrastructure.po.PurchaseApplyItemPO;
import com.erp.purchase.infrastructure.po.PurchaseApplyPO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface PurchaseApplyPoConvert {
    PurchaseApplyPoConvert INSTANCE = Mappers.getMapper(PurchaseApplyPoConvert.class);

    @Mappings({
            @Mapping(target = "items", ignore = true),
            @Mapping(target = "applyInfo", expression = "java(new ApplyInfo(purchaseApplyPO.getApplyNo(), purchaseApplyPO.getApplyDate(), purchaseApplyPO.getApplicant(), purchaseApplyPO.getApplicantName(), purchaseApplyPO.getAuditStatus(), purchaseApplyPO.getTotalAmount(), purchaseApplyPO.getRemark()))")
    })
    PurchaseApply purchaseApplyPOToEntity(PurchaseApplyPO purchaseApplyPO);

    @Mappings({
            @Mapping(target = "items", source = "items")
    })
    default PurchaseApply purchaseApplyPOToEntity(PurchaseApplyPO purchaseApplyPO, List<PurchaseApplyItemPO> purchaseApplyItemPOs) {
        PurchaseApply purchaseApply = purchaseApplyPOToEntity(purchaseApplyPO);
        if (purchaseApplyItemPOs != null && !purchaseApplyItemPOs.isEmpty()) {
            purchaseApply.setItems(purchaseApplyItemPOsToEntities(purchaseApplyItemPOs));
        }
        return purchaseApply;
    }

    @Mappings({
            @Mapping(target = "applyNo", source = "applyInfo.applyNo"),
            @Mapping(target = "applyDate", source = "applyInfo.applyDate"),
            @Mapping(target = "applicant", source = "applyInfo.applicant"),
            @Mapping(target = "applicantName", source = "applyInfo.applicantName"),
            @Mapping(target = "auditStatus", source = "applyInfo.auditStatus"),
            @Mapping(target = "totalAmount", source = "applyInfo.totalAmount"),
            @Mapping(target = "remark", source = "applyInfo.remark")
    })
    PurchaseApplyPO purchaseApplyToPO(PurchaseApply purchaseApply);

    @Mappings({
            @Mapping(target = "purchaseApplyId", source = "purchaseApply.id")
    })
    List<PurchaseApplyItemPO> purchaseApplyItemsToPOs(List<PurchaseApplyItem> items);

    default List<PurchaseApplyItemPO> purchaseApplyItemsToPOs(PurchaseApply purchaseApply) {
        if (purchaseApply == null || purchaseApply.getItems() == null) {
            return null;
        }
        return purchaseApplyItemsToPOs(purchaseApply.getItems());
    }

    @Mappings({
            @Mapping(target = "applyItemInfo", expression = "java(new ApplyItemInfo(purchaseApplyItemPO.getMaterialId(), purchaseApplyItemPO.getApplyQuantity(), purchaseApplyItemPO.getPurpose()))")
    })
    PurchaseApplyItem purchaseApplyItemPOToEntity(PurchaseApplyItemPO purchaseApplyItemPO);

    List<PurchaseApplyItem> purchaseApplyItemPOsToEntities(List<PurchaseApplyItemPO> purchaseApplyItemPOs);

    @Mappings({
            @Mapping(target = "materialId", source = "applyItemInfo.materialId"),
            @Mapping(target = "applyQuantity", source = "applyItemInfo.applyQuantity"),
            @Mapping(target = "purpose", source = "applyItemInfo.purpose")
    })
    PurchaseApplyItemPO purchaseApplyItemToPO(PurchaseApplyItem purchaseApplyItem);
}
