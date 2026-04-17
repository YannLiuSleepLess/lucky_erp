package com.erp.finance.infrastructure.convert;

import com.erp.finance.domain.entity.AccountsReceivable;
import com.erp.finance.domain.entity.valueObject.ReceivableInfo;
import com.erp.finance.infrastructure.po.AccountsReceivablePO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

@Mapper
public interface AccountsReceivablePoConvert {

    AccountsReceivablePoConvert INSTANCE = Mappers.getMapper(AccountsReceivablePoConvert.class);

    @Mapping(target = "receivableNo", source = "receivableInfo.receivableNo")
    @Mapping(target = "saleOrderId", source = "receivableInfo.saleOrderId")
    @Mapping(target = "customerId", source = "receivableInfo.customerId")
    @Mapping(target = "receivableAmount", source = "receivableInfo.receivableAmount")
    @Mapping(target = "collectedAmount", source = "receivableInfo.collectedAmount")
    @Mapping(target = "uncollectedAmount", source = "receivableInfo.uncollectedAmount")
    @Mapping(target = "dueDate", source = "receivableInfo.dueDate")
    @Mapping(target = "status", source = "receivableInfo.status")
    AccountsReceivablePO toPO(AccountsReceivable accountsReceivable);

    @Mapping(target = "receivableInfo", source = ".", qualifiedByName = "toReceivableInfo")
    AccountsReceivable toEntity(AccountsReceivablePO po);

    @Named("toReceivableInfo")
    default ReceivableInfo toReceivableInfo(AccountsReceivablePO po) {
        return new ReceivableInfo(
                po.getReceivableNo(),
                po.getSaleOrderId(),
                po.getCustomerId(),
                po.getReceivableAmount(),
                po.getCollectedAmount(),
                po.getUncollectedAmount(),
                po.getDueDate(),
                po.getStatus()
        );
    }
}
