package com.erp.purchase.application.assembler;

import com.erp.purchase.application.dto.*;
import com.erp.purchase.domain.entity.PurchaseApply;
import com.erp.purchase.domain.entity.PurchaseApplyItem;
import com.erp.purchase.domain.entity.valueobject.ApplyInfo;
import com.erp.purchase.domain.entity.valueobject.ApplyItemInfo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.ArrayList;
import java.util.List;

/**
 * 采购申请对象转换器
 * <p>基于MapStruct实现DTO、Entity、PO之间的对象转换</p>
 *
 * @author ERP Team
 */
@Mapper(componentModel = "spring")
public interface PurchaseApplyConvert {
    PurchaseApplyConvert INSTANCE = Mappers.getMapper(PurchaseApplyConvert.class);

    /**
     * 将采购申请创建请求DTO转换为实体对象
     * <p>创建时由后端自动生成id、applyNo、applyDate、totalAmount、auditStatus</p>
     *
     * @param createReqDTO 采购申请创建请求DTO
     * @return 采购申请实体对象
     */
    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "tenantId", ignore = true),
            @Mapping(target = "applyInfo", expression = "java(buildApplyInfoFromCreate(createReqDTO))"),
            @Mapping(target = "items", expression = "java(convertApplyItemListFromCreate(createReqDTO.getItems()))")
    })
    PurchaseApply purchaseApplyCreateReqDTOToEntityConvert(PurchaseApplyCreateReqDTO createReqDTO);

    /**
     * 将采购申请请求DTO转换为实体对象（用于更新）
     *
     * <p>创建时忽略前端传入的id、applyNo、applyDate、totalAmount、auditStatus，由后端自动生成</p>
     *
     * @param purchaseApplyReqDTO 采购申请请求DTO
     * @return 采购申请实体对象
     */
    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "tenantId", ignore = true),
            @Mapping(target = "applyInfo", expression = "java(buildApplyInfo(purchaseApplyReqDTO))"),
            @Mapping(target = "items", expression = "java(convertApplyItemList(purchaseApplyReqDTO.getItems()))")
    })
    PurchaseApply purchaseApplyReqDTOToEntityConvert(PurchaseApplyReqDTO purchaseApplyReqDTO);

    /**
     * 将采购申请实体对象转换为响应DTO
     *
     * @param purchaseApply 采购申请实体对象
     * @return 采购申请响应DTO
     */
    @Mappings({
            @Mapping(target = "applyNo", source = "applyInfo.applyNo"),
            @Mapping(target = "applyDate", source = "applyInfo.applyDate"),
            @Mapping(target = "applicant", source = "applyInfo.applicant"),
            @Mapping(target = "applicantName", source = "applyInfo.applicantName"),
            @Mapping(target = "totalAmount", source = "applyInfo.totalAmount"),
            @Mapping(target = "auditStatus", source = "applyInfo.auditStatus"),
            @Mapping(target = "remark", source = "applyInfo.remark"),
            @Mapping(target = "items", expression = "java(convertApplyItemRespList(purchaseApply.getItems()))")
    })
    PurchaseApplyRespDTO purchaseApplyToDTO(PurchaseApply purchaseApply);

    /**
     * 从创建请求DTO构建申请信息值对象
     *
     * @param dto 采购申请创建请求DTO
     * @return 申请信息值对象
     */
    default ApplyInfo buildApplyInfoFromCreate(PurchaseApplyCreateReqDTO dto) {
        if (dto == null) {
            return null;
        }
        // 创建时这些字段由Service层设置，这里只传applicant、applicantName和remark
        return new ApplyInfo(
                null,  // applyNo 由后端生成
                null,  // applyDate 由后端设置
                dto.getApplicant(),
                dto.getApplicantName(),
                null,  // auditStatus 由后端设置
                null,  // totalAmount 由后端计算
                dto.getRemark()
        );
    }

    /**
     * 构建申请信息值对象（用于更新）
     *
     * @param dto 采购申请请求DTO
     * @return 申请信息值对象
     */
    default ApplyInfo buildApplyInfo(PurchaseApplyReqDTO dto) {
        if (dto == null) {
            return null;
        }
        return new ApplyInfo(
                dto.getApplyNo(),
                dto.getApplyDate(),
                dto.getApplicant(),
                dto.getApplicantName(),
                dto.getAuditStatus(),
                dto.getTotalAmount(),
                dto.getRemark()
        );
    }

    /**
     * 从创建请求DTO转换申请明细列表
     *
     * @param itemDTOs 申请明细创建请求DTO列表
     * @return 申请明细实体列表
     */
    default List<PurchaseApplyItem> convertApplyItemListFromCreate(List<PurchaseApplyItemCreateReqDTO> itemDTOs) {
        if (itemDTOs == null) {
            return new ArrayList<>();
        }
        List<PurchaseApplyItem> items = new ArrayList<>();
        for (PurchaseApplyItemCreateReqDTO itemDTO : itemDTOs) {
            items.add(purchaseApplyItemCreateReqDTOToEntity(itemDTO));
        }
        return items;
    }

    /**
     * 从更新请求DTO转换申请明细列表
     *
     * @param itemDTOs 申请明细更新请求DTO列表
     * @return 申请明细实体列表
     */
    default List<PurchaseApplyItem> convertApplyItemListFromUpdate(List<PurchaseApplyItemUpdateReqDTO> itemDTOs) {
        if (itemDTOs == null) {
            return new ArrayList<>();
        }
        List<PurchaseApplyItem> items = new ArrayList<>();
        for (PurchaseApplyItemUpdateReqDTO itemDTO : itemDTOs) {
            items.add(purchaseApplyItemUpdateReqDTOToEntity(itemDTO));
        }
        return items;
    }

    /**
     * 将申请明细创建请求DTO转换为实体对象
     *
     * @param itemDTO 申请明细创建请求DTO
     * @return 申请明细实体对象
     */
    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "purchaseApplyId", ignore = true),
            @Mapping(target = "applyItemInfo", expression = "java(buildApplyItemInfoFromCreate(itemDTO))")
    })
    PurchaseApplyItem purchaseApplyItemCreateReqDTOToEntity(PurchaseApplyItemCreateReqDTO itemDTO);

    /**
     * 将申请明细更新请求DTO转换为实体对象
     *
     * @param itemDTO 申请明细更新请求DTO
     * @return 申请明细实体对象
     */
    @Mappings({
            @Mapping(target = "id", source = "id"),  // 更新时保留ID
            @Mapping(target = "purchaseApplyId", ignore = true),
            @Mapping(target = "applyItemInfo", expression = "java(buildApplyItemInfoFromUpdate(itemDTO))")
    })
    PurchaseApplyItem purchaseApplyItemUpdateReqDTOToEntity(PurchaseApplyItemUpdateReqDTO itemDTO);

    /**
     * 从创建请求DTO构建申请明细信息值对象
     *
     * @param dto 申请明细创建请求DTO
     * @return 申请明细信息值对象
     */
    default ApplyItemInfo buildApplyItemInfoFromCreate(PurchaseApplyItemCreateReqDTO dto) {
        if (dto == null) {
            return null;
        }
        return new ApplyItemInfo(
                dto.getMaterialId(),
                dto.getApplyQuantity(),
                dto.getPurpose()
        );
    }

    /**
     * 从更新请求DTO构建申请明细信息值对象
     *
     * @param dto 申请明细更新请求DTO
     * @return 申请明细信息值对象
     */
    default ApplyItemInfo buildApplyItemInfoFromUpdate(PurchaseApplyItemUpdateReqDTO dto) {
        if (dto == null) {
            return null;
        }
        return new ApplyItemInfo(
                dto.getMaterialId(),
                dto.getApplyQuantity(),
                dto.getPurpose()
        );
    }

    /**
     * 转换申请明细列表（用于更新）
     *
     * @param itemDTOs 申请明细请求DTO列表
     * @return 申请明细实体列表
     */
    default List<PurchaseApplyItem> convertApplyItemList(List<PurchaseApplyItemReqDTO> itemDTOs) {
        if (itemDTOs == null) {
            return new ArrayList<>();
        }
        List<PurchaseApplyItem> items = new ArrayList<>();
        for (PurchaseApplyItemReqDTO itemDTO : itemDTOs) {
            items.add(purchaseApplyItemReqDTOToEntity(itemDTO));
        }
        return items;
    }

    /**
     * 将申请明细请求DTO转换为实体对象
     * <p>创建时忽略前端传入的id和purchaseApplyId，由后端自动设置</p>
     *
     * @param itemDTO 申请明细请求DTO
     * @return 申请明细实体对象
     */
    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "purchaseApplyId", ignore = true),
            @Mapping(target = "applyItemInfo", expression = "java(buildApplyItemInfo(itemDTO))")
    })
    PurchaseApplyItem purchaseApplyItemReqDTOToEntity(PurchaseApplyItemReqDTO itemDTO);

    /**
     * 构建申请明细信息值对象
     *
     * @param dto 申请明细请求DTO
     * @return 申请明细信息值对象
     */
    default ApplyItemInfo buildApplyItemInfo(PurchaseApplyItemReqDTO dto) {
        if (dto == null) {
            return null;
        }
        return new ApplyItemInfo(
                dto.getMaterialId(),
                dto.getApplyQuantity(),
                dto.getPurpose()
        );
    }

    /**
     * 转换申请明细实体列表为响应DTO列表
     *
     * @param items 申请明细实体列表
     * @return 申请明细响应DTO列表
     */
    default List<PurchaseApplyItemRespDTO> convertApplyItemRespList(List<PurchaseApplyItem> items) {
        if (items == null) {
            return new ArrayList<>();
        }
        List<PurchaseApplyItemRespDTO> itemDTOs = new ArrayList<>();
        for (PurchaseApplyItem item : items) {
            itemDTOs.add(purchaseApplyItemToRespDTO(item));
        }
        return itemDTOs;
    }

    /**
     * 将申请明细实体对象转换为响应DTO
     *
     * @param item 申请明细实体对象
     * @return 申请明细响应DTO
     */
    @Mappings({
            @Mapping(target = "purchaseApplyId", source = "purchaseApplyId"),
            @Mapping(target = "materialId", source = "applyItemInfo.materialId"),
            @Mapping(target = "applyQuantity", source = "applyItemInfo.applyQuantity"),
            @Mapping(target = "purpose", source = "applyItemInfo.purpose")
    })
    PurchaseApplyItemRespDTO purchaseApplyItemToRespDTO(PurchaseApplyItem item);
}
