package com.erp.sale.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.common.exception.BusinessException;
import com.erp.common.exception.ErrorCodeEnum;
import com.erp.common.result.PageResult;
import com.erp.common.tenant.TenantContextHolder;
import com.erp.common.utils.BusinessNoGenerator;
import com.erp.sale.application.assembler.SaleQuoteAssembler;
import com.erp.sale.constant.SaleQuoteStatusConstant;
import com.erp.sale.domain.dto.MaterialInfoDTO;
import com.erp.sale.domain.dto.req.SaleQuotePageQueryReqDTO;
import com.erp.sale.domain.dto.req.SaleQuoteReqDTO;
import com.erp.sale.domain.dto.resp.SaleQuoteItemDTO;
import com.erp.sale.domain.dto.resp.SaleQuoteItemRespDTO;
import com.erp.sale.domain.dto.resp.SaleQuoteRespDTO;
import com.erp.sale.domain.entity.SaleOrder;
import com.erp.sale.domain.entity.SaleQuote;
import com.erp.sale.domain.entity.valueobject.SaleQuoteInfo;
import com.erp.sale.domain.repository.BasicDataRepository;
import com.erp.sale.domain.repository.SaleOrderRepository;
import com.erp.sale.domain.repository.SaleQuoteRepository;
import com.erp.sale.domain.service.QuoteToOrderDomainService;
import com.erp.sale.exception.SaleErrorCodeEnum;
import com.erp.sale.infrastructure.convert.SaleQuotePageConvert;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 销售报价应用服务
 * 负责销售报价的业务流程编排
 *
 * @author ERP Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SaleQuoteAppService {

    private final SaleQuoteRepository saleQuoteRepository;
    private final SaleOrderRepository saleOrderRepository;
    private final QuoteToOrderDomainService quoteToOrderDomainService;
    private final BusinessNoGenerator businessNoGenerator;
    private final BasicDataRepository basicDataRepository;

    /**
     * 创建销售报价单
     *
     * @param reqDTO 销售报价请求DTO
     * @return 销售报价响应DTO
     */
    @Transactional(rollbackFor = Exception.class)
    public SaleQuoteRespDTO createQuote(SaleQuoteReqDTO reqDTO) {
        // 如果前端没有传报价单号，则自动生成
        if (reqDTO.getQuoteNo() == null || reqDTO.getQuoteNo().trim().isEmpty()) {
            reqDTO.setQuoteNo(businessNoGenerator.generateSaleQuoteNo());
        }

        SaleQuote saleQuote = SaleQuoteAssembler.INSTANCE.quoteDTOToEntityConvert(reqDTO);
        saleQuote.setTenantId(TenantContextHolder.getTenantId());

        // 业务逻辑：计算报价项的小计金额
        if (saleQuote.getItems() != null) {
            for (var item : saleQuote.getItems()) {
                if (item.getQuantity() != null && item.getQuoteUnitPrice() != null) {
                    item.setSubtotal(item.getQuantity().multiply(item.getQuoteUnitPrice()));
                }
            }
        }

        // 业务逻辑：设置初始状态为草稿
        var quoteInfo = saleQuote.getQuoteInfo();
        if (quoteInfo != null) {
            var updatedInfo = new SaleQuoteInfo(
                    quoteInfo.getQuoteNo(),
                    quoteInfo.getQuoteDate(),
                    quoteInfo.getCustomerId(),
                    quoteInfo.getCustomerName(),
                    SaleQuoteStatusConstant.STATUS_DRAFT,  // 设置初始状态
                    quoteInfo.getValidityPeriod(),
                    quoteInfo.getRemark()
            );
            saleQuote.setQuoteInfo(updatedInfo);
        }

        SaleQuote savedQuote = saleQuoteRepository.insert(saleQuote);
        return SaleQuoteAssembler.INSTANCE.quoteToDTO(savedQuote);
    }

    /**
     * 根据ID查询销售报价单
     *
     * @param id 报价单ID
     * @return 销售报价响应DTO
     */
    public SaleQuoteRespDTO getQuoteById(Long id) {
        SaleQuote saleQuote = saleQuoteRepository.findById(id);
        SaleQuoteRespDTO respDTO = SaleQuoteAssembler.INSTANCE.quoteToDTO(saleQuote);

        // 批量查询物料信息并填充到明细中
        if (respDTO.getItems() != null && !respDTO.getItems().isEmpty()) {
            List<Long> materialIds = respDTO.getItems().stream()
                    .map(SaleQuoteItemRespDTO::getMaterialId)
                    .distinct()
                    .collect(Collectors.toList());

            try {
                Map<String, MaterialInfoDTO> materialMap =
                        basicDataRepository.batchQueryMaterials(materialIds);

                if (materialMap != null) {
                    // 填充物料信息
                    for (SaleQuoteItemRespDTO itemDTO : respDTO.getItems()) {
                        String materialIdStr = String.valueOf(itemDTO.getMaterialId());
                        MaterialInfoDTO material = materialMap.get(materialIdStr);
                        if (material != null) {
                            itemDTO.setMaterialCode(material.getMaterialCode());
                            itemDTO.setMaterialName(material.getMaterialName());
                            itemDTO.setSpecification(material.getSpec());
                            itemDTO.setUnit(material.getUnit());
                        }
                    }
                }
            } catch (RuntimeException e) {
                log.warn("批量查询物料信息失败，报价单ID: {}", id, e);
            }
        }

        return respDTO;
    }

    /**
     * 根据客户ID查询销售报价单列表
     *
     * @param customerId 客户ID
     * @return 销售报价响应DTO列表
     */
    public List<SaleQuoteRespDTO> getQuotesByCustomerId(Long customerId) {
        List<SaleQuote> saleQuotes = saleQuoteRepository.findByCustomerId(customerId);
        return SaleQuoteAssembler.INSTANCE.quotesToDTOs(saleQuotes);
    }

    /**
     * 更新销售报价单
     *
     * @param reqDTO 销售报价请求DTO
     * @return 销售报价响应DTO
     */
    @Transactional(rollbackFor = Exception.class)
    public SaleQuoteRespDTO updateQuote(SaleQuoteReqDTO reqDTO) {
        // 验证ID是否存在
        if (reqDTO.getId() == null) {
            throw new BusinessException(SaleErrorCodeEnum.SALE_QUOTE_ID_REQUIRED);
        }

        // 验证报价单是否存在
        SaleQuote existingQuote = saleQuoteRepository.findById(reqDTO.getId());
        if (existingQuote == null) {
            throw new BusinessException(SaleErrorCodeEnum.SALE_QUOTE_NOT_FOUND);
        }

        // 检查报价单状态，只有草稿状态的报价单才能被修改
        Integer currentStatus = existingQuote.getQuoteInfo().getStatus();
        if (currentStatus != SaleQuoteStatusConstant.STATUS_DRAFT) {
            throw new BusinessException(SaleErrorCodeEnum.SALE_QUOTE_STATUS_INVALID_FOR_UPDATE);
        }

        SaleQuote saleQuote = SaleQuoteAssembler.INSTANCE.quoteDTOToEntityConvert(reqDTO);
        // 保持原有状态不变
        var updatedQuoteInfo = new SaleQuoteInfo(
                saleQuote.getQuoteInfo().getQuoteNo(),
                saleQuote.getQuoteInfo().getQuoteDate(),
                saleQuote.getQuoteInfo().getCustomerId(),
                saleQuote.getQuoteInfo().getCustomerName(),
                currentStatus, // 保持原状态
                saleQuote.getQuoteInfo().getValidityPeriod(),
                saleQuote.getQuoteInfo().getRemark()
        );
        saleQuote.setTenantId(TenantContextHolder.getTenantId());
        // 使用实体提供的更新方法，避免反射破坏封装
        saleQuote.updateQuoteInfo(updatedQuoteInfo);

        SaleQuote updatedQuote = saleQuoteRepository.update(saleQuote);
        return SaleQuoteAssembler.INSTANCE.quoteToDTO(updatedQuote);
    }

    /**
     * 删除销售报价单
     *
     * @param id 报价单ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteQuote(Long id) {
        saleQuoteRepository.deleteById(id);
    }

    /**
     * 将报价单转换为订单
     *
     * @param quoteId 报价单ID
     * @return 销售报价响应DTO
     */
    @Transactional(rollbackFor = Exception.class)
    public SaleQuoteRespDTO convertToOrder(Long quoteId) {
        SaleQuote saleQuote = saleQuoteRepository.findById(quoteId);

        // 转换报价单为订单
        SaleOrder saleOrder = quoteToOrderDomainService.convertQuoteToOrder(saleQuote);
        saleOrderRepository.save(saleOrder);

        // 更新报价单状态为“已转订单”
        saleQuoteRepository.updateStatus(quoteId, com.erp.sale.constant.SaleQuoteStatusConstant.STATUS_CONVERTED);

        return SaleQuoteAssembler.INSTANCE.quoteToDTO(saleQuote);
    }

    /**
     * 分页查询销售报价
     * <p>支持按报价单编号（模糊）、客户ID进行组合查询</p>
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 销售报价分页结果
     */
    @Transactional(readOnly = true)
    public PageResult<SaleQuoteItemDTO> pageQuery(SaleQuotePageQueryReqDTO queryReqDTO) {
        // 调用仓储层进行分页查询
        IPage<SaleQuote> saleQuotePage = saleQuoteRepository.pageQuery(queryReqDTO);

        // 使用MapStruct转换销售报价列表
        List<SaleQuoteItemDTO> itemList = SaleQuotePageConvert.INSTANCE.saleQuoteListToItemDTOList(saleQuotePage.getRecords());

        return PageResult.of(
                saleQuotePage.getTotal(),
                saleQuotePage.getPages(),
                (int) saleQuotePage.getCurrent(),
                (int) saleQuotePage.getSize(),
                itemList
        );
    }

    /**
     * 取消销售报价单
     *
     * @param quoteId 报价单ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void cancelQuote(Long quoteId) {
        SaleQuote saleQuote = saleQuoteRepository.findById(quoteId);
        if (saleQuote == null) {
            throw new BusinessException(SaleErrorCodeEnum.SALE_QUOTE_NOT_FOUND);
        }

        Integer status = saleQuote.getQuoteInfo().getStatus();
        if (status == null) {
            throw new BusinessException(ErrorCodeEnum.VALIDATION_ERROR);
        }

        // 只有草稿状态的报价单才能取消
        if (status != SaleQuoteStatusConstant.STATUS_DRAFT) {
            throw new BusinessException(SaleErrorCodeEnum.SALE_QUOTE_STATUS_INVALID_FOR_CANCEL);
        }

        // 更新报价单状态为"已取消"
        saleQuoteRepository.updateStatus(quoteId, SaleQuoteStatusConstant.STATUS_CANCELLED);
    }
}
