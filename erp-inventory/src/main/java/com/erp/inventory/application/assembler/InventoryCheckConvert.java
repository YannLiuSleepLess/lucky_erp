package com.erp.inventory.application.assembler;

import com.erp.inventory.domain.dto.InventoryCheckItemReqDTO;
import com.erp.inventory.domain.dto.InventoryCheckItemRespDTO;
import com.erp.inventory.domain.dto.InventoryCheckReqDTO;
import com.erp.inventory.domain.dto.InventoryCheckRespDTO;
import com.erp.inventory.domain.dto.resp.InventoryCheckPageDTO;
import com.erp.inventory.domain.entity.InventoryCheck;
import com.erp.inventory.domain.entity.InventoryCheckItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface InventoryCheckConvert {
    InventoryCheckConvert INSTANCE = Mappers.getMapper(InventoryCheckConvert.class);

    @Mappings({
            @Mapping(source = "checkNo", target = "checkInfo.checkNo"),
            @Mapping(source = "checkDate", target = "checkInfo.checkDate"),
            @Mapping(source = "warehouseId", target = "checkInfo.warehouseId"),
            @Mapping(source = "warehouseName", target = "checkInfo.warehouseName"),
            @Mapping(source = "status", target = "checkInfo.status"),
            @Mapping(source = "remark", target = "checkInfo.remark"),
            @Mapping(target = "items", source = "items")
    })
    InventoryCheck inventoryCheckReqDTOToEntityConvert(InventoryCheckReqDTO inventoryCheckReqDTO);

    @Mappings({
            @Mapping(target = "tenantId", source = "tenantId"),
            @Mapping(target = "checkNo", source = "checkInfo.checkNo"),
            @Mapping(target = "checkDate", source = "checkInfo.checkDate"),
            @Mapping(target = "warehouseId", source = "checkInfo.warehouseId"),
            @Mapping(target = "warehouseName", source = "checkInfo.warehouseName"),
            @Mapping(target = "status", source = "checkInfo.status"),
            @Mapping(target = "remark", source = "checkInfo.remark"),
            @Mapping(target = "items", source = "items")
    })
    InventoryCheckRespDTO inventoryCheckToDTO(InventoryCheck inventoryCheck);

    /**
     * 转换盘点单实体为分页DTO（仅基础字段）
     * <p>统计数据由应用服务层计算</p>
     */
    @Mappings({
            @Mapping(target = "checkNo", source = "checkInfo.checkNo"),
            @Mapping(target = "checkDate", source = "checkInfo.checkDate"),
            @Mapping(target = "warehouseId", source = "checkInfo.warehouseId"),
            @Mapping(target = "warehouseName", source = "checkInfo.warehouseName"),
            @Mapping(target = "status", source = "checkInfo.status"),
            @Mapping(target = "remark", source = "checkInfo.remark")
    })
    InventoryCheckPageDTO inventoryCheckToPageDTO(InventoryCheck inventoryCheck);

    /**
     * 转换盘点明细实体列表为响应DTO列表
     * <p>MapStruct自动生成实现</p>
     */
    List<InventoryCheckItemRespDTO> convertItemRespList(List<InventoryCheckItem> items);

    @Mappings({
            @Mapping(target = "inventoryCheckId", source = "inventoryCheckId"),
            @Mapping(source = "materialId", target = "checkItemInfo.materialId"),
            @Mapping(source = "systemQuantity", target = "checkItemInfo.systemInventoryQuantity"),
            @Mapping(source = "actualQuantity", target = "checkItemInfo.actualInventoryQuantity"),
            @Mapping(source = "diffQuantity", target = "checkItemInfo.differenceQuantity"),
            @Mapping(source = "diffReason", target = "checkItemInfo.differenceReason"),
            @Mapping(target = "checkItemInfo.batchNo", ignore = true),
            @Mapping(target = "checkItemInfo.locationNo", ignore = true)
    })
    InventoryCheckItem inventoryCheckItemReqDTOToEntity(InventoryCheckItemReqDTO itemDTO);

    @Mappings({
            @Mapping(target = "inventoryCheckId", source = "inventoryCheckId"),
            @Mapping(target = "materialId", source = "checkItemInfo.materialId"),
            @Mapping(target = "systemQuantity", source = "checkItemInfo.systemInventoryQuantity"),
            @Mapping(target = "actualQuantity", source = "checkItemInfo.actualInventoryQuantity"),
            @Mapping(target = "diffQuantity", source = "checkItemInfo.differenceQuantity"),
            @Mapping(target = "diffReason", source = "checkItemInfo.differenceReason")
    })
    InventoryCheckItemRespDTO inventoryCheckItemToRespDTO(InventoryCheckItem item);
}
