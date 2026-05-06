package com.erp.sale.infrastructure.feign;

import com.erp.common.result.R;
import com.erp.sale.domain.dto.MaterialInfoDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * 基础数据服务Feign客户端
 */
@FeignClient(name = "erp-basic-data", path = "/api/basic")
public interface BasicDataFeignClient {

    /**
     * 批量查询物料信息
     *
     * @param materialIds 物料ID列表
     * @return Map<物料ID, 物料信息>
     */
    @GetMapping("/material/batch-query")
    R<Map<String, MaterialInfoDTO>> batchQueryMaterials(@RequestParam("materialIds") List<Long> materialIds);

    /**
     * 查询客户名称
     *
     * @param customerId 客户ID
     * @return 客户名称
     */
    @GetMapping("/customer/name")
    R<String> getCustomerName(@RequestParam("customerId") Long customerId);

    /**
     * 查询仓库名称
     *
     * @param warehouseId 仓库ID
     * @return 仓库名称
     */
    @GetMapping("/warehouse/name")
    R<String> getWarehouseName(@RequestParam("warehouseId") Long warehouseId);

}
