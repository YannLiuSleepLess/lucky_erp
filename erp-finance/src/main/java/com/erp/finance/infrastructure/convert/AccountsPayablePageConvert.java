package com.erp.finance.infrastructure.convert;

import com.erp.finance.domain.dto.resp.AccountsPayableItemDTO;
import com.erp.finance.domain.entity.AccountsPayable;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 应付账款分页查询对象转换器
 * <p>负责应付账款实体与分页响应项DTO之间的转换，使用MapStruct实现高性能映射</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Mapper
public interface AccountsPayablePageConvert {

    AccountsPayablePageConvert INSTANCE = Mappers.getMapper(AccountsPayablePageConvert.class);

    /**
     * 应付账款实体转分页响应项DTO
     *
     * @param accountsPayable 应付账款实体
     * @return 分页响应项DTO
     */
    @Mapping(target = "payableNo", source = "payableInfo.payableNo")
    @Mapping(target = "purchaseOrderId", source = "payableInfo.purchaseOrderId")
    @Mapping(target = "purchaseOrderNo", source = "payableInfo.purchaseOrderNo")
    @Mapping(target = "supplierId", source = "payableInfo.supplierId")
    @Mapping(target = "supplierName", source = "payableInfo.supplierName")
    @Mapping(target = "payableAmount", source = "payableInfo.payableAmount")
    @Mapping(target = "paidAmount", source = "payableInfo.paidAmount")
    @Mapping(target = "unpaidAmount", source = "payableInfo.unpaidAmount")
    @Mapping(target = "dueDate", source = "payableInfo.dueDate")
    @Mapping(target = "status", source = "payableInfo.status")
    @Mapping(target = "createTime", source = "createTime")
    @Mapping(target = "updateTime", source = "updateTime")
    AccountsPayableItemDTO toItemDTO(AccountsPayable accountsPayable);

    /**
     * 应付账款实体列表转分页响应项DTO列表
     *
     * @param accountsPayableList 应付账款实体列表
     * @return 分页响应项DTO列表
     */
    List<AccountsPayableItemDTO> toItemListDTO(List<AccountsPayable> accountsPayableList);
}
