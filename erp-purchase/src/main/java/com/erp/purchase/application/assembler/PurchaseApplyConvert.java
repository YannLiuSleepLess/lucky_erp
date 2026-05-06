package com.erp.purchase.application.assembler;

import com.erp.purchase.domain.dto.*;
import com.erp.purchase.domain.entity.PurchaseApply;
import com.erp.purchase.domain.entity.PurchaseApplyItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 采购申请对象转换器
 * <p>基于MapStruct实现DTO、Entity之间的纯数据转换，不包含业务逻辑</p>
 *
 * @author ERP Team
 */
@Mapper(componentModel = "spring")
public interface PurchaseApplyConvert {
    PurchaseApplyConvert INSTANCE = Mappers.getMapper(PurchaseApplyConvert.class);

    /**
     * 将采购申请创建请求DTO转换为实体对象
     * <p>仅做数据映射，不设置id、applyNo、applyDate、totalAmount、auditStatus等业务字段</p>
     *
     * @param createReqDTO 采购申请创建请求DTO
     * @return 采购申请实体对象
     */
    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "tenantId", ignore = true),
            @Mapping(source = "applicant", target = "applyInfo.applicant"),
            @Mapping(source = "applicantName", target = "applyInfo.applicantName"),
            @Mapping(source = "remark", target = "applyInfo.remark"),
            @Mapping(target = "applyInfo.applyNo", ignore = true),
            @Mapping(target = "applyInfo.applyDate", ignore = true),
            @Mapping(target = "applyInfo.auditStatus", ignore = true),
            @Mapping(target = "applyInfo.totalAmount", ignore = true),
            @Mapping(target = "items", source = "items")
    })
    PurchaseApply purchaseApplyCreateReqDTOToEntityConvert(PurchaseApplyCreateReqDTO createReqDTO);

    /**
     * 将采购申请请求DTO转换为实体对象（用于更新）
     * <p>仅做数据映射，不设置id、tenantId等业务字段</p>
     *
     * @param purchaseApplyReqDTO 采购申请请求DTO
     * @return 采购申请实体对象
     */
    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "tenantId", ignore = true),
            @Mapping(source = "applyNo", target = "applyInfo.applyNo"),
            @Mapping(source = "applyDate", target = "applyInfo.applyDate"),
            @Mapping(source = "applicant", target = "applyInfo.applicant"),
            @Mapping(source = "applicantName", target = "applyInfo.applicantName"),
            @Mapping(source = "auditStatus", target = "applyInfo.auditStatus"),
            @Mapping(source = "totalAmount", target = "applyInfo.totalAmount"),
            @Mapping(source = "remark", target = "applyInfo.remark"),
            @Mapping(target = "items", source = "items")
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
            @Mapping(target = "executionStatus", source = "executionStatus"),
            @Mapping(target = "remark", source = "applyInfo.remark")
    })
    PurchaseApplyRespDTO purchaseApplyToDTO(PurchaseApply purchaseApply);

    /**
     * 转换申请明细实体列表为响应DTO列表
     * <p>MapStruct自动生成实现</p>
     *
     * @param items 申请明细实体列表
     * @return 申请明细响应DTO列表
     */
    List<PurchaseApplyItemRespDTO> convertApplyItemRespList(List<PurchaseApplyItem> items);

    /**
     * 将申请明细创建请求DTO转换为实体对象
     * <p>仅做数据映射，不设置id、purchaseApplyId等业务字段</p>
     *
     * @param itemDTO 申请明细创建请求DTO
     * @return 申请明细实体对象
     */
    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "purchaseApplyId", ignore = true),
            @Mapping(source = "materialId", target = "applyItemInfo.materialId"),
            @Mapping(source = "applyQuantity", target = "applyItemInfo.applyQuantity"),
            @Mapping(source = "purpose", target = "applyItemInfo.purpose")
    })
    PurchaseApplyItem purchaseApplyItemCreateReqDTOToEntity(PurchaseApplyItemCreateReqDTO itemDTO);

    /**
     * 将申请明细更新请求DTO转换为实体对象
     * <p>仅做数据映射，不设置purchaseApplyId等业务字段</p>
     *
     * @param itemDTO 申请明细更新请求DTO
     * @return 申请明细实体对象
     */
    @Mappings({
            @Mapping(target = "id", source = "id"),  // 更新时保留ID
            @Mapping(target = "purchaseApplyId", ignore = true),
            @Mapping(source = "materialId", target = "applyItemInfo.materialId"),
            @Mapping(source = "applyQuantity", target = "applyItemInfo.applyQuantity"),
            @Mapping(source = "purpose", target = "applyItemInfo.purpose")
    })
    PurchaseApplyItem purchaseApplyItemUpdateReqDTOToEntity(PurchaseApplyItemUpdateReqDTO itemDTO);

    /**
     * 将申请明细请求DTO转换为实体对象
     * <p>仅做数据映射，不设置id和purchaseApplyId等业务字段</p>
     *
     * @param itemDTO 申请明细请求DTO
     * @return 申请明细实体对象
     */
    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "purchaseApplyId", ignore = true),
            @Mapping(source = "materialId", target = "applyItemInfo.materialId"),
            @Mapping(source = "applyQuantity", target = "applyItemInfo.applyQuantity"),
            @Mapping(source = "purpose", target = "applyItemInfo.purpose")
    })
    PurchaseApplyItem purchaseApplyItemReqDTOToEntity(PurchaseApplyItemReqDTO itemDTO);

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
