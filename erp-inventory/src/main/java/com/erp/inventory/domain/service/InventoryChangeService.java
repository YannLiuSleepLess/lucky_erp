package com.erp.inventory.domain.service;

import com.erp.inventory.domain.entity.InboundOrder;
import com.erp.inventory.domain.entity.OutboundOrder;
import com.erp.inventory.domain.entity.TransferOrder;

public interface InventoryChangeService {

    void handleInbound(InboundOrder inboundOrder);

    void handleOutbound(OutboundOrder outboundOrder);

    void handleTransfer(TransferOrder transferOrder);
}
