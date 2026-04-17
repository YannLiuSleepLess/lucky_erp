package com.erp.finance.infrastructure.convert;

import com.erp.finance.application.dto.resp.PaymentRecordItemDTO;
import com.erp.finance.domain.entity.AccountsPayable;
import com.erp.finance.domain.entity.PaymentRecord;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 付款记录分页查询对象转换器
 * <p>负责付款记录实体与分页响应项DTO之间的转换，使用MapStruct实现高性能映射</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Mapper
public interface PaymentRecordPageConvert {

    PaymentRecordPageConvert INSTANCE = Mappers.getMapper(PaymentRecordPageConvert.class);

    /**
     * 付款记录实体转分页响应项DTO
     *
     * @param paymentRecord 付款记录实体
     * @return 分页响应项DTO
     */
    @Mapping(target = "paymentNo", source = "paymentInfo.paymentNo")
    @Mapping(target = "paymentDate", source = "paymentInfo.paymentDate")
    @Mapping(target = "paymentAmount", source = "paymentInfo.paymentAmount")
    @Mapping(target = "paymentMethod", source = "paymentInfo.paymentMethod")
    @Mapping(target = "remark", source = "paymentInfo.remark")
    @Mapping(target = "payableNo", ignore = true)
    @Mapping(target = "supplierId", ignore = true)
    @Mapping(target = "supplierName", ignore = true)
    PaymentRecordItemDTO toItemDTO(PaymentRecord paymentRecord);

    /**
     * 付款记录实体列表转分页响应项DTO列表
     *
     * @param paymentRecordList 付款记录实体列表
     * @return 分页响应项DTO列表
     */
    List<PaymentRecordItemDTO> toItemListDTO(List<PaymentRecord> paymentRecordList);

    /**
     * 填充应付账款信息到付款记录DTO列表
     *
     * @param itemDTOList        付款记录DTO列表
     * @param accountsPayableMap 应付账款Map（key: 应付账款ID, value: 应付账款实体）
     * @return 填充后的付款记录DTO列表
     */
    default List<PaymentRecordItemDTO> fillAccountsPayableInfo(
            List<PaymentRecordItemDTO> itemDTOList,
            Map<Long, AccountsPayable> accountsPayableMap) {
        if (itemDTOList == null || accountsPayableMap == null) {
            return itemDTOList;
        }

        return itemDTOList.stream()
                .peek(dto -> {
                    if (dto.getAccountsPayableId() != null) {
                        AccountsPayable accountsPayable = accountsPayableMap.get(dto.getAccountsPayableId());
                        if (accountsPayable != null && accountsPayable.getPayableInfo() != null) {
                            dto.setPayableNo(accountsPayable.getPayableInfo().getPayableNo());
                            dto.setSupplierId(accountsPayable.getPayableInfo().getSupplierId());
                            dto.setSupplierName(accountsPayable.getPayableInfo().getSupplierName());
                        }
                    }
                })
                .collect(Collectors.toList());
    }
}
