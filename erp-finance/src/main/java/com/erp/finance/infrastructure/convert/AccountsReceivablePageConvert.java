package com.erp.finance.infrastructure.convert;

import com.erp.finance.application.dto.resp.AccountsReceivableItemDTO;
import com.erp.finance.domain.entity.AccountsReceivable;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 应收账款分页查询对象转换器
 * <p>负责应收账款实体与分页响应项DTO之间的转换，使用MapStruct实现高性能映射</p>
 *
 * @author ERP System
 * @since 1.0
 */
@Mapper
public interface AccountsReceivablePageConvert {

    AccountsReceivablePageConvert INSTANCE = Mappers.getMapper(AccountsReceivablePageConvert.class);

    /**
     * 应收账款实体转分页响应项DTO
     *
     * @param accountsReceivable 应收账款实体
     * @return 分页响应项DTO
     */
    AccountsReceivableItemDTO toItemDTO(AccountsReceivable accountsReceivable);

    /**
     * 应收账款实体列表转分页响应项DTO列表
     *
     * @param accountsReceivableList 应收账款实体列表
     * @return 分页响应项DTO列表
     */
    List<AccountsReceivableItemDTO> toItemListDTO(List<AccountsReceivable> accountsReceivableList);
}
