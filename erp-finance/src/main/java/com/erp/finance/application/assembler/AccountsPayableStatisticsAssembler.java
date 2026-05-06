package com.erp.finance.application.assembler;

import com.erp.finance.domain.dto.resp.AccountsPayableStatisticsDTO;
import com.erp.finance.domain.entity.valueObject.AccountsPayableStatistics;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

/**
 * 应付账款统计结果转换器
 * <p>负责领域层值对象与应用层DTO之间的相互转换</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Mapper
public interface AccountsPayableStatisticsAssembler {

    AccountsPayableStatisticsAssembler INSTANCE = Mappers.getMapper(AccountsPayableStatisticsAssembler.class);

    /**
     * 将领域层值对象转换为应用层响应DTO
     *
     * @param statistics 领域层统计结果值对象
     * @return 应用层统计结果DTO
     */
    @Mapping(target = "unpaidRatio", ignore = true) // 未付占比在AppService中计算
    @Mapping(target = "monthlyPaymentAmount", ignore = true)
    // 本月付款额在AppService中设置
    AccountsPayableStatisticsDTO toDTO(AccountsPayableStatistics statistics);

    /**
     * 将应用层请求DTO转换为领域层值对象（如果需要）
     *
     * @param dto 应用层统计结果DTO
     * @return 领域层统计结果值对象
     */
    AccountsPayableStatistics toValueObject(AccountsPayableStatisticsDTO dto);
}
