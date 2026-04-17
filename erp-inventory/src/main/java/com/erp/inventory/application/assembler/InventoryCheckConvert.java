package com.erp.inventory.application.assembler;

import com.erp.inventory.application.dto.InventoryCheckItemReqDTO;
import com.erp.inventory.application.dto.InventoryCheckItemRespDTO;
import com.erp.inventory.application.dto.InventoryCheckReqDTO;
import com.erp.inventory.application.dto.InventoryCheckRespDTO;
import com.erp.inventory.domain.entity.InventoryCheck;
import com.erp.inventory.domain.entity.InventoryCheckItem;
import com.erp.inventory.domain.entity.valueobject.CheckInfo;
import com.erp.inventory.domain.entity.valueobject.CheckItemInfo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Mapper(componentModel = "spring")
public interface InventoryCheckConvert {
    InventoryCheckConvert INSTANCE = Mappers.getMapper(InventoryCheckConvert.class);

    @Mappings({
            @Mapping(target = "tenantId", source = "tenantId"),
            @Mapping(target = "checkInfo", expression = "java(buildCheckInfo(inventoryCheckReqDTO))"),
            @Mapping(target = "items", expression = "java(convertItemList(inventoryCheckReqDTO.getItems()))")
    })
    InventoryCheck inventoryCheckReqDTOToEntityConvert(InventoryCheckReqDTO inventoryCheckReqDTO);

    @Mappings({
            @Mapping(target = "tenantId", source = "tenantId"),
            @Mapping(target = "checkNo", source = "checkInfo.checkNo"),
            @Mapping(target = "checkDate", source = "checkInfo.checkDate"),
            @Mapping(target = "warehouseId", source = "checkInfo.warehouseId"),
            @Mapping(target = "status", source = "checkInfo.status"),
            @Mapping(target = "remark", source = "checkInfo.remark"),
            @Mapping(target = "items", expression = "java(convertItemRespList(inventoryCheck.getItems()))")
    })
    InventoryCheckRespDTO inventoryCheckToDTO(InventoryCheck inventoryCheck);

    default CheckInfo buildCheckInfo(InventoryCheckReqDTO dto) {
        if (dto == null) {
            return null;
        }
        return new CheckInfo(
                dto.getCheckNo(),
                dto.getCheckDate(),
                dto.getWarehouseId(),
                dto.getStatus(),
                dto.getRemark()
        );
    }

    default List<InventoryCheckItem> convertItemList(List<InventoryCheckItemReqDTO> itemDTOs) {
        if (CollectionUtils.isEmpty(itemDTOs)) {
            return Collections.emptyList();
        }
        List<InventoryCheckItem> items = new ArrayList<>();
        for (InventoryCheckItemReqDTO itemDTO : itemDTOs) {
            items.add(inventoryCheckItemReqDTOToEntity(itemDTO));
        }
        return items;
    }

    @Mappings({
            @Mapping(target = "inventoryCheckId", source = "inventoryCheckId"),
            @Mapping(target = "checkItemInfo", expression = "java(buildCheckItemInfo(itemDTO))")
    })
    InventoryCheckItem inventoryCheckItemReqDTOToEntity(InventoryCheckItemReqDTO itemDTO);

    default CheckItemInfo buildCheckItemInfo(InventoryCheckItemReqDTO dto) {
        if (dto == null) {
            return null;
        }
        return new CheckItemInfo(
                dto.getMaterialId(),
                dto.getSystemQuantity(),
                dto.getActualQuantity(),
                dto.getDiffQuantity(),
                dto.getDiffReason(),
                null, // batchNo
                null  // locationNo
        );
    }

    default List<InventoryCheckItemRespDTO> convertItemRespList(List<InventoryCheckItem> items) {
        if (CollectionUtils.isEmpty(items)) {
            return Collections.emptyList();
        }
        List<InventoryCheckItemRespDTO> itemDTOs = new ArrayList<>();
        for (InventoryCheckItem item : items) {
            itemDTOs.add(inventoryCheckItemToRespDTO(item));
        }
        return itemDTOs;
    }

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
