package com.erp.finance.infrastructure.convert;

import com.erp.finance.domain.entity.AccountsPayable;
import com.erp.finance.domain.entity.valueObject.PayableInfo;
import com.erp.finance.infrastructure.po.AccountsPayablePO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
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

    @Mapping(target = "payableInfo", source = ".", qualifiedByName = "toPayableInfo")
    AccountsPayable toEntity(AccountsPayablePO po);

    @Named("toPayableInfo")
    default PayableInfo toPayableInfo(AccountsPayablePO po) {
        return new PayableInfo(
                po.getPayableNo(),
                po.getPurchaseOrderId(),
                po.getPurchaseOrderNo(),
                po.getSupplierId(),
                po.getSupplierName(),
                po.getPayableAmount(),
                po.getPaidAmount(),
                po.getUnpaidAmount(),
                po.getDueDate(),
                po.getStatus()
        );
    }
}
