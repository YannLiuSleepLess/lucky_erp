package com.erp.purchase.domain.service;

import com.erp.purchase.domain.dto.DefaultSupplierInfoDTO;
import com.erp.purchase.domain.entity.PurchaseOrder;

import java.util.List;
import java.util.Map;

/**
 * 采购申请转订单领域服务接口
 * <p>定义采购申请转换为采购订单的领域业务逻辑规范</p>
 *
 * @author ERP Team
 */
public interface PurchaseApplyToOrderService {

    /**
     * 将采购申请转换为采购订单列表(按供应商自动拆单)
     *
     * @param purchaseApplyId     采购申请ID
     * @param materialSupplierMap 供应商信息映射（用于填充冗余字段）
     * @return 转换后的采购订单列表
     */
    List<PurchaseOrder> convertToOrders(Long purchaseApplyId, Map<Long, DefaultSupplierInfoDTO> materialSupplierMap);

    /**
     * 判断采购申请是否可以转换为订单
     *
     * @param purchaseApplyId 采购申请ID
     * @return true-可以转换，false-不可以转换
     */
    boolean canConvert(Long purchaseApplyId);
}
