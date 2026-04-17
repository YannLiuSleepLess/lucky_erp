package com.erp.finance.application.assembler;

import com.erp.finance.application.dto.PaymentRecordDTO;
import com.erp.finance.domain.entity.PaymentRecord;
import com.erp.finance.domain.entity.valueObject.PaymentInfo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

/**
 * 付款记录对象转换器
 * <p>负责付款记录实体与DTO之间的相互转换，使用MapStruct实现高性能映射</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Mapper
public interface PaymentRecordAssembler {

    PaymentRecordAssembler INSTANCE = Mappers.getMapper(PaymentRecordAssembler.class);

    @Mapping(target = "paymentNo", source = "paymentInfo.paymentNo")
    @Mapping(target = "paymentDate", source = "paymentInfo.paymentDate")
    @Mapping(target = "paymentAmount", source = "paymentInfo.paymentAmount")
    @Mapping(target = "paymentMethod", source = "paymentInfo.paymentMethod")
    @Mapping(target = "remark", source = "paymentInfo.remark")
    PaymentRecordDTO toDTO(PaymentRecord paymentRecord);

    @Mapping(target = "paymentInfo", source = ".", qualifiedByName = "toPaymentInfo")
    PaymentRecord toEntity(PaymentRecordDTO paymentRecordDTO);

    @Named("toPaymentInfo")
    default PaymentInfo toPaymentInfo(PaymentRecordDTO dto) {
        return new PaymentInfo(
                dto.getPaymentNo(),
                dto.getPaymentDate(),
                dto.getPaymentAmount(),
                dto.getPaymentMethod(),
                dto.getRemark()
        );
    }
}
