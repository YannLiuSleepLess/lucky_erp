package com.erp.basic.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.basic.application.assembler.SupplierConvert;
import com.erp.basic.application.assembler.SupplierPageConvert;
import com.erp.basic.application.dto.SupplierItemDTO;
import com.erp.basic.application.dto.SupplierReqDTO;
import com.erp.basic.application.dto.SupplierRespDTO;
import com.erp.basic.application.dto.req.SupplierPageQueryReqDTO;
import com.erp.basic.domain.entity.Material;
import com.erp.basic.domain.entity.MaterialSupplierRelation;
import com.erp.basic.domain.entity.Supplier;
import com.erp.basic.domain.entity.valueobject.SupplierInfo;
import com.erp.basic.domain.repository.MaterialRepository;
import com.erp.basic.domain.repository.SupplierRepository;
import com.erp.basic.exception.BasicDataErrorCodeEnum;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 供应商应用服务
 * 负责供应商相关的业务流程编排
 *
 * @author ERP Team
 */
@Service
@RequiredArgsConstructor
public class SupplierAppService {

    private final SupplierRepository supplierRepository;
    private final MaterialRepository materialRepository;

    @Transactional(rollbackFor = Exception.class)
    public void createSupplier(SupplierReqDTO reqDTO) {
        Supplier supplier = SupplierConvert.INSTANCE.supplierReqDTOToEntityConvert(reqDTO);
        supplierRepository.save(supplier);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateSupplier(SupplierReqDTO reqDTO) {
        if (reqDTO.getId() == null) {
            throw new BusinessException(BasicDataErrorCodeEnum.SUPPLIER_ID_REQUIRED);
        }
        Supplier existingSupplier = supplierRepository.findById(reqDTO.getId());
        if (existingSupplier == null) {
            throw new BusinessException(BasicDataErrorCodeEnum.SUPPLIER_NOT_FOUND);
        }

        SupplierInfo newInfo = new SupplierInfo(
                reqDTO.getSupplierName(),
                reqDTO.getSupplierCode(),
                reqDTO.getMainCategory(),
                reqDTO.getSettlementMethod(),
                reqDTO.getSupplyCycle(),
                reqDTO.getTaxpayerType(),
                reqDTO.getContactPerson(),
                reqDTO.getContactPhone(),
                reqDTO.getAddress(),
                reqDTO.getCreditRating(),
                reqDTO.getUnifiedSocialCreditCode()
        );
        existingSupplier.updateInfo(newInfo);
        supplierRepository.update(existingSupplier);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteSupplier(Long id) {
        Supplier supplier = supplierRepository.findById(id);
        if (supplier == null) {
            throw new BusinessException(BasicDataErrorCodeEnum.SUPPLIER_NOT_FOUND);
        }
        supplierRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public SupplierRespDTO getSupplierById(Long id) {
        Supplier supplier = supplierRepository.findById(id);
        if (supplier == null) {
            throw new BusinessException(BasicDataErrorCodeEnum.SUPPLIER_NOT_FOUND);
        }

        SupplierRespDTO respDTO = SupplierConvert.INSTANCE.supplierToDTO(supplier);

        // 查询该供应商关联的物料关系
        List<MaterialSupplierRelation> relations =
                supplierRepository.findMaterialRelationsBySupplierId(id);

        if (relations != null && !relations.isEmpty()) {
            List<SupplierRespDTO.SupplierMaterialRelationDTO> materialRelations = relations.stream().map(relation -> {
                SupplierRespDTO.SupplierMaterialRelationDTO dto = new SupplierRespDTO.SupplierMaterialRelationDTO();
                dto.setId(relation.getId());
                dto.setMaterialId(relation.getMaterialId());
                dto.setSupplyPrice(relation.getSupplyPrice());
                dto.setDeliveryDays(relation.getDeliveryDays());
                dto.setIsDefault(relation.getIsDefault());
                dto.setStatus(relation.getStatus());

                // 查询物料信息
                Material material = materialRepository.findById(relation.getMaterialId());
                if (material != null) {
                    dto.setMaterialName(material.getMaterialInfo().getMaterialName());
                    dto.setMaterialCode(material.getMaterialInfo().getMaterialCode());
                }

                return dto;
            }).collect(Collectors.toList());

            respDTO.setMaterialRelations(materialRelations);
        }

        return respDTO;
    }

    @Transactional(readOnly = true)
    public List<SupplierRespDTO> getSupplierList() {
        List<Supplier> suppliers = supplierRepository.findAll();
        return suppliers.stream()
                .map(SupplierConvert.INSTANCE::supplierToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SupplierRespDTO> getSuppliersByStatus(Integer status) {
        List<Supplier> suppliers = supplierRepository.findByStatus(status);
        return suppliers.stream()
                .map(SupplierConvert.INSTANCE::supplierToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(rollbackFor = Exception.class)
    public void enableSupplier(Long id) {
        Supplier supplier = supplierRepository.findById(id);
        if (supplier == null) {
            throw new BusinessException(BasicDataErrorCodeEnum.SUPPLIER_NOT_FOUND);
        }
        supplier.enable();
        supplierRepository.update(supplier);
    }

    @Transactional(rollbackFor = Exception.class)
    public void disableSupplier(Long id) {
        Supplier supplier = supplierRepository.findById(id);
        if (supplier == null) {
            throw new BusinessException(BasicDataErrorCodeEnum.SUPPLIER_NOT_FOUND);
        }

        // 校验:检查是否有已启用物料使用该供应商作为默认供应商
        List<Material> materials = materialRepository.findByDefaultSupplierIdAndEnabled(id);
        if (!materials.isEmpty()) {
            // 获取第一个物料的name用于提示
            String materialName = materials.get(0).getMaterialInfo().getMaterialName();
            String errorMsg = String.format(
                    BasicDataErrorCodeEnum.SUPPLIER_USED_AS_DEFAULT.getMessage(),
                    materialName
            );
            throw new BusinessException(BasicDataErrorCodeEnum.SUPPLIER_USED_AS_DEFAULT.getCode(), errorMsg);
        }

        supplier.disable();
        supplierRepository.update(supplier);
    }

    /**
     * 分页查询供应商
     *
     * @param reqDTO 分页查询请求参数
     * @return 供应商分页结果
     */
    @Transactional(readOnly = true)
    public PageResult<SupplierItemDTO> pageQuerySuppliers(SupplierPageQueryReqDTO reqDTO) {
        // 执行分页查询
        IPage<Supplier> supplierPage = supplierRepository.pageQuery(reqDTO);

        // 使用MapStruct转换列表数据
        List<SupplierItemDTO> itemDTOList = SupplierPageConvert.INSTANCE.supplierListToItemDTOList(supplierPage.getRecords());

        return PageResult.of(
                supplierPage.getTotal(),
                supplierPage.getPages(),
                (int) supplierPage.getCurrent(),
                (int) supplierPage.getSize(),
                itemDTOList
        );
    }

    /**
     * 根据关键词条件查询供应商（支持编码和名称模糊查询）
     * 不传关键词则查询全部，限制返回20条
     *
     * @param keyword 查询关键词（可选）
     * @return 供应商列表（最多20条）
     */
    @Transactional(readOnly = true)
    public List<SupplierItemDTO> querySuppliersByKeyword(String keyword) {
        List<Supplier> suppliers;

        if (keyword == null || keyword.trim().isEmpty()) {
            // 不传关键词，查询全部，限制20条
            suppliers = supplierRepository.findAll();
            if (suppliers.size() > 20) {
                suppliers = suppliers.subList(0, 20);
            }
        } else {
            // 传关键词，按条件查询，限制20条
            suppliers = supplierRepository.findByKeyword(keyword.trim());
            if (suppliers.size() > 20) {
                suppliers = suppliers.subList(0, 20);
            }
        }

        return SupplierPageConvert.INSTANCE.supplierListToItemDTOList(suppliers);
    }

    /**
     * 查询供应商名称（供其他微服务调用）
     *
     * @param supplierId 供应商ID
     * @return 供应商名称，未找到则返回null
     */
    @Transactional(readOnly = true)
    public String getSupplierName(Long supplierId) {
        if (supplierId == null) {
            return null;
        }
        Supplier supplier = supplierRepository.findById(supplierId);
        if (supplier == null || supplier.getSupplierInfo() == null) {
            return null;
        }
        return supplier.getSupplierInfo().getSupplierName();
    }
}
