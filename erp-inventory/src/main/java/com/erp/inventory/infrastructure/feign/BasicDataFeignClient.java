package com.erp.inventory.infrastructure.feign;

import com.erp.common.result.R;
import com.erp.inventory.domain.dto.MaterialInfoDTO;
import com.erp.inventory.domain.dto.WarehouseInfoDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * 基础数据服务Feign客户端
 * 用于库存服务调用基础数据服务获取物料和仓库信息
 *
 * @author ERP Team
 */
@FeignClient(name = "erp-basic-data", path = "/api/basic")
public interface BasicDataFeignClient {

    /**
     * 批量查询物料信息
     *
     * @param materialIds 物料ID列表
     * @return Map<物料ID, 物料信息DTO>
     */
    @GetMapping("/material/batch-query")
    R<Map<Long, MaterialInfoDTO>> batchQueryMaterials(@RequestParam("materialIds") List<Long> materialIds);

    /**
     * 批量查询仓库信息
     *
     * @param warehouseIds 仓库ID列表
     * @return Map<仓库ID, 仓库信息DTO>
     */
    @GetMapping("/warehouse/batch-query")
    R<Map<Long, WarehouseInfoDTO>> batchQueryWarehouses(@RequestParam("warehouseIds") List<Long> warehouseIds);
}
