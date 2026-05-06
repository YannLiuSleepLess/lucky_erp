package com.erp.finance.infrastructure.convert;

import com.erp.finance.domain.entity.AccountsPayable;
import com.erp.finance.infrastructure.po.AccountsPayablePO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface AccountsPayablePoConvert {

    AccountsPayablePoConvert INSTANCE = Mappers.getMapper(AccountsPayablePoConvert.class);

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
    AccountsPayablePO toPO(AccountsPayable accountsPayable);

    @Mapping(target = "payableInfo.payableNo", source = "payableNo")
    @Mapping(target = "payableInfo.purchaseOrderId", source = "purchaseOrderId")
    @Mapping(target = "payableInfo.purchaseOrderNo", source = "purchaseOrderNo")
    @Mapping(target = "payableInfo.supplierId", source = "supplierId")
    @Mapping(target = "payableInfo.supplierName", source = "supplierName")
    @Mapping(target = "payableInfo.payableAmount", source = "payableAmount")
    @Mapping(target = "payableInfo.paidAmount", source = "paidAmount")
    @Mapping(target = "payableInfo.unpaidAmount", source = "unpaidAmount")
    @Mapping(target = "payableInfo.dueDate", source = "dueDate")
    @Mapping(target = "payableInfo.status", source = "status")
    AccountsPayable toEntity(AccountsPayablePO po);
}
