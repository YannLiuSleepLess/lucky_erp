package com.erp.finance.application.assembler;

import com.erp.finance.domain.dto.resp.AccountsReceivableStatisticsDTO;
import com.erp.finance.domain.entity.valueObject.AccountsReceivableStatistics;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

/**
 * 应收账款统计结果转换器
 * <p>负责领域层值对象与应用层DTO之间的相互转换</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Mapper
public interface AccountsReceivableStatisticsAssembler {

    AccountsReceivableStatisticsAssembler INSTANCE = Mappers.getMapper(AccountsReceivableStatisticsAssembler.class);

    /**
     * 将领域层值对象转换为应用层响应DTO
     *
     * @param statistics 领域层统计结果值对象
     * @return 应用层统计结果DTO
     */
    @Mapping(target = "uncollectedRatio", ignore = true)
    // 未收占比在AppService中计算
    AccountsReceivableStatisticsDTO toDTO(AccountsReceivableStatistics statistics);

    /**
     * 将应用层请求DTO转换为领域层值对象（如果需要）
     *
     * @param dto 应用层统计结果DTO
     * @return 领域层统计结果值对象
     */
    AccountsReceivableStatistics toValueObject(AccountsReceivableStatisticsDTO dto);
}
