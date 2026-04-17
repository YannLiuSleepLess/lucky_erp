package com.erp.sale.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.common.result.PageResult;
import com.erp.common.tenant.TenantContextHolder;
import com.erp.sale.application.assembler.SaleQuoteAssembler;
import com.erp.sale.application.dto.req.SaleQuotePageQueryReqDTO;
import com.erp.sale.application.dto.req.SaleQuoteReqDTO;
import com.erp.sale.application.dto.resp.SaleQuoteItemDTO;
import com.erp.sale.application.dto.resp.SaleQuoteRespDTO;
import com.erp.sale.domain.entity.SaleOrder;
import com.erp.sale.domain.entity.SaleQuote;
import com.erp.sale.domain.repository.SaleOrderRepository;
import com.erp.sale.domain.repository.SaleQuoteRepository;
import com.erp.sale.domain.service.QuoteToOrderDomainService;
import com.erp.sale.infrastructure.convert.SaleQuotePageConvert;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 销售报价应用服务
 * 负责销售报价的业务流程编排
 *
 * @author ERP Team
 */
@Service
@RequiredArgsConstructor
public class SaleQuoteAppService {

    private final SaleQuoteRepository saleQuoteRepository;
    private final SaleOrderRepository saleOrderRepository;
    private final QuoteToOrderDomainService quoteToOrderDomainService;

    /**
     * 创建销售报价单
     *
     * @param reqDTO 销售报价请求DTO
     * @return 销售报价响应DTO
     */
    @Transactional(rollbackFor = Exception.class)
    public SaleQuoteRespDTO createQuote(SaleQuoteReqDTO reqDTO) {
        SaleQuote saleQuote = SaleQuoteAssembler.INSTANCE.quoteDTOToEntityConvert(reqDTO);
        saleQuote.setTenantId(TenantContextHolder.getTenantId());
        SaleQuote savedQuote = saleQuoteRepository.save(saleQuote);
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
        return SaleQuoteAssembler.INSTANCE.quoteToDTO(saleQuote);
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
        SaleQuote saleQuote = SaleQuoteAssembler.INSTANCE.quoteDTOToEntityConvert(reqDTO);
        saleQuote.setTenantId(TenantContextHolder.getTenantId());
        SaleQuote updatedQuote = saleQuoteRepository.save(saleQuote);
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
        SaleOrder saleOrder = quoteToOrderDomainService.convertQuoteToOrder(saleQuote);
        saleOrderRepository.save(saleOrder);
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
}
