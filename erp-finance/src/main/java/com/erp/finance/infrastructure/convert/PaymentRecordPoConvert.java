package com.erp.finance.infrastructure.convert;

import com.erp.finance.domain.entity.PaymentRecord;
import com.erp.finance.domain.entity.valueObject.PaymentInfo;
import com.erp.finance.infrastructure.po.PaymentRecordPO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

@Mapper
public interface PaymentRecordPoConvert {

    PaymentRecordPoConvert INSTANCE = Mappers.getMapper(PaymentRecordPoConvert.class);

    @Mapping(target = "paymentNo", source = "paymentInfo.paymentNo")
    @Mapping(target = "paymentDate", source = "paymentInfo.paymentDate")
    @Mapping(target = "paymentAmount", source = "paymentInfo.paymentAmount")
    @Mapping(target = "paymentMethod", source = "paymentInfo.paymentMethod")
    @Mapping(target = "remark", source = "paymentInfo.remark")
    PaymentRecordPO toPO(PaymentRecord paymentRecord);

    @Mapping(target = "paymentInfo", source = ".", qualifiedByName = "toPaymentInfo")
    PaymentRecord toEntity(PaymentRecordPO po);

    @Named("toPaymentInfo")
    default PaymentInfo toPaymentInfo(PaymentRecordPO po) {
        return new PaymentInfo(
                po.getPaymentNo(),
                po.getPaymentDate(),
                po.getPaymentAmount(),
                po.getPaymentMethod(),
                po.getRemark()
        );
    }
}
