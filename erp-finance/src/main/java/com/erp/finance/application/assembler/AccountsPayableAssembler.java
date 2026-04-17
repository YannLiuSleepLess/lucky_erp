package com.erp.finance.application.assembler;

import com.erp.finance.application.dto.AccountsPayableDTO;
import com.erp.finance.application.dto.PaymentRecordDTO;
import com.erp.finance.domain.entity.AccountsPayable;
import com.erp.finance.domain.entity.PaymentRecord;
import com.erp.finance.domain.entity.valueObject.PayableInfo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 应付账款对象转换器
 * <p>负责应付账款实体与DTO之间的相互转换，使用MapStruct实现高性能映射</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Mapper(uses = PaymentRecordAssembler.class)
public interface AccountsPayableAssembler {

    AccountsPayableAssembler INSTANCE = Mappers.getMapper(AccountsPayableAssembler.class);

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
    @Mapping(target = "paymentRecords", source = "paymentRecords", qualifiedByName = "toPaymentRecordDTOList")
    AccountsPayableDTO toDTO(AccountsPayable accountsPayable);

    @Mapping(target = "payableInfo", expression = "java(toPayableInfo(accountsPayableDTO))")
    @Mapping(target = "paymentRecords", source = "paymentRecords", qualifiedByName = "toPaymentRecordList")
    AccountsPayable toEntity(AccountsPayableDTO accountsPayableDTO);

    @Named("toPayableInfo")
    default PayableInfo toPayableInfo(AccountsPayableDTO dto) {
        return new PayableInfo(
                dto.getPayableNo(),
                dto.getPurchaseOrderId(),
                dto.getPurchaseOrderNo(),
                dto.getSupplierId(),
                dto.getSupplierName(),
                dto.getPayableAmount(),
                dto.getPaidAmount(),
                dto.getUnpaidAmount(),
                dto.getDueDate(),
                dto.getStatus()
        );
    }

    @Named("toPaymentRecordDTOList")
    default List<PaymentRecordDTO> toPaymentRecordDTOList(List<PaymentRecord> paymentRecords) {
        if (paymentRecords == null) {
            return null;
        }
        return paymentRecords.stream().map(PaymentRecordAssembler.INSTANCE::toDTO).toList();
    }

    @Named("toPaymentRecordList")
    default List<PaymentRecord> toPaymentRecordList(List<PaymentRecordDTO> paymentRecordDTOs) {
        if (paymentRecordDTOs == null) {
            return null;
        }
        return paymentRecordDTOs.stream().map(PaymentRecordAssembler.INSTANCE::toEntity).toList();
    }
}
