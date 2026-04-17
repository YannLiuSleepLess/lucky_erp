package com.erp.basic.domain.service.impl;

import com.erp.basic.domain.entity.Supplier;
import com.erp.basic.domain.entity.valueobject.SupplierInfo;
import com.erp.basic.domain.repository.SupplierRepository;
import com.erp.basic.domain.service.SupplierDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Random;

/**
 * 供应商领域服务实现
 * 领域服务：协调多个聚合根或处理跨聚合的业务逻辑
 *
 * @author ERP Team
 */
@Service
@RequiredArgsConstructor
public class SupplierDomainServiceImpl implements SupplierDomainService {

    private final SupplierRepository supplierRepository;

    @Override
    public void createSupplier(Supplier supplier) {
        // 领域服务负责协调创建供应商和评估信用等级的业务流程
        supplierRepository.save(supplier);
        evaluateCreditLevel(supplier.getId());
    }

    @Override
    public void updateSupplier(Supplier supplier) {
        supplierRepository.save(supplier);
    }

    @Override
    public void deleteSupplier(Long supplierId) {
        supplierRepository.deleteById(supplierId);
    }

    @Override
    public Supplier getSupplierById(Long supplierId) {
        return supplierRepository.findById(supplierId);
    }

    @Override
    public void evaluateCreditLevel(Long supplierId) {
        Supplier supplier = supplierRepository.findById(supplierId);
        if (supplier != null) {
            String creditRating = calculateCreditLevel(supplier);
            // 创建新的 SupplierInfo 对象，因为 SupplierInfo 是不可变的
            SupplierInfo newSupplierInfo = new SupplierInfo(
                    supplier.getSupplierInfo().getSupplierName(),
                    supplier.getSupplierInfo().getSupplierCode(),
                    supplier.getSupplierInfo().getMainCategory(),
                    supplier.getSupplierInfo().getSettlementMethod(),
                    supplier.getSupplierInfo().getSupplyCycle(),
                    supplier.getSupplierInfo().getTaxpayerType(),
                    supplier.getSupplierInfo().getContactPerson(),
                    supplier.getSupplierInfo().getContactPhone(),
                    supplier.getSupplierInfo().getAddress(),
                    creditRating,
                    supplier.getSupplierInfo().getUnifiedSocialCreditCode()
            );
            supplier.updateInfo(newSupplierInfo);
            supplierRepository.save(supplier);
        }
    }

    @Override
    public boolean isSupplierValid(Long supplierId) {
        Supplier supplier = supplierRepository.findById(supplierId);
        return supplier != null;
    }

    /**
     * 计算信用等级
     * TODO: 应该基于实际业务规则（如供货质量、交货准时率等）来计算
     *
     * @param supplier 供应商实体
     * @return 信用等级(A/B/C/D)
     */
    private String calculateCreditLevel(Supplier supplier) {
        String[] levels = {"A", "B", "C", "D"};
        Random random = new Random();
        return levels[random.nextInt(levels.length)];
    }
}
