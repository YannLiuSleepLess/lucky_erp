package com.erp.purchase.infrastructure.convert;

import com.erp.purchase.application.dto.StockInItemDTO;
import com.erp.purchase.infrastructure.po.StockInPO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 采购入库单分页查询转换器
 * 用于将StockInPO转换为StockInItemDTO
 *
 * @author ERP Team
 */
@Mapper
public interface StockInPageConvert {
    StockInPageConvert INSTANCE = Mappers.getMapper(StockInPageConvert.class);

    /**
     * 将StockInPO转换为StockInItemDTO
     *
     * @param po 采购入库单PO
     * @return 采购入库单ItemDTO
     */
    StockInItemDTO poToItemDTO(StockInPO po);

    /**
     * 将StockInPO列表转换为StockInItemDTO列表
     *
     * @param poList 采购入库单PO列表
     * @return 采购入库单ItemDTO列表
     */
    List<StockInItemDTO> poListToItemDTOList(List<StockInPO> poList);
}
