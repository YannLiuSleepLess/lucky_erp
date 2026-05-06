package com.erp.finance.infrastructure.convert;

import com.erp.finance.domain.entity.AccountsReceivable;
import com.erp.finance.infrastructure.po.AccountsReceivablePO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface AccountsReceivablePoConvert {

    AccountsReceivablePoConvert INSTANCE = Mappers.getMapper(AccountsReceivablePoConvert.class);

    @Mapping(target = "receivableNo", source = "receivableInfo.receivableNo")
    @Mapping(target = "saleOrderId", source = "receivableInfo.saleOrderId")
    @Mapping(target = "saleOrderNo", source = "receivableInfo.saleOrderNo")
    @Mapping(target = "customerId", source = "receivableInfo.customerId")
    @Mapping(target = "customerName", source = "receivableInfo.customerName")
    @Mapping(target = "receivableAmount", source = "receivableInfo.receivableAmount")
    @Mapping(target = "collectedAmount", source = "receivableInfo.collectedAmount")
    @Mapping(target = "uncollectedAmount", source = "receivableInfo.uncollectedAmount")
    @Mapping(target = "dueDate", source = "receivableInfo.dueDate")
    @Mapping(target = "status", source = "receivableInfo.status")
    AccountsReceivablePO toPO(AccountsReceivable accountsReceivable);

    @Mapping(target = "receivableInfo.receivableNo", source = "receivableNo")
    @Mapping(target = "receivableInfo.saleOrderId", source = "saleOrderId")
    @Mapping(target = "receivableInfo.saleOrderNo", source = "saleOrderNo")
    @Mapping(target = "receivableInfo.customerId", source = "customerId")
    @Mapping(target = "receivableInfo.customerName", source = "customerName")
    @Mapping(target = "receivableInfo.receivableAmount", source = "receivableAmount")
    @Mapping(target = "receivableInfo.collectedAmount", source = "collectedAmount")
    @Mapping(target = "receivableInfo.uncollectedAmount", source = "uncollectedAmount")
    @Mapping(target = "receivableInfo.dueDate", source = "dueDate")
    @Mapping(target = "receivableInfo.status", source = "status")
    @Mapping(target = "createTime", source = "createTime")
    @Mapping(target = "updateTime", source = "updateTime")
    AccountsReceivable toEntity(AccountsReceivablePO po);
}
