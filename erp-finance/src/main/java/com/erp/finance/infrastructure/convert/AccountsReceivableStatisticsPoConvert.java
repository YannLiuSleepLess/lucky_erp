package com.erp.finance.infrastructure.convert;

import com.erp.finance.domain.entity.valueObject.AccountsReceivableStatistics;
import com.erp.finance.infrastructure.po.AccountsReceivableStatisticsPO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * 应收账款统计结果PO与领域值对象转换器
 * <p>负责基础设施层PO与领域层值对象之间的转换</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Mapper
public interface AccountsReceivableStatisticsPoConvert {

    AccountsReceivableStatisticsPoConvert INSTANCE = Mappers.getMapper(AccountsReceivableStatisticsPoConvert.class);

    /**
     * 将基础设施层PO转换为领域层值对象
     *
     * @param po 基础设施层统计结果PO
     * @return 领域层统计结果值对象
     */
    AccountsReceivableStatistics toValueObject(AccountsReceivableStatisticsPO po);

    /**
     * 将领域层值对象转换为基础设施层PO（如果需要）
     *
     * @param valueObject 领域层统计结果值对象
     * @return 基础设施层统计结果PO
     */
    AccountsReceivableStatisticsPO toPO(AccountsReceivableStatistics valueObject);
}
