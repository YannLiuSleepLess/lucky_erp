package com.erp.sale.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.common.result.PageResult;
import com.erp.common.tenant.TenantContextHolder;
import com.erp.sale.application.assembler.StockOutAssembler;
import com.erp.sale.application.dto.req.StockOutPageQueryReqDTO;
import com.erp.sale.application.dto.req.StockOutReqDTO;
import com.erp.sale.application.dto.resp.StockOutItemDTO;
import com.erp.sale.application.dto.resp.StockOutRespDTO;
import com.erp.sale.domain.entity.StockOut;
import com.erp.sale.domain.repository.StockOutRepository;
import com.erp.sale.infrastructure.convert.StockOutPageConvert;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 销售出库单应用服务
 * <p>负责销售出库单的业务流程编排</p>
 *
 * @author ERP Team
 */
@Service
@RequiredArgsConstructor
public class StockOutAppService {

    private final StockOutRepository stockOutRepository;

    /**
     * 创建销售出库单
     *
     * @param reqDTO 销售出库单请求DTO
     * @return 销售出库单响应DTO
     */
    @Transactional(rollbackFor = Exception.class)
    public StockOutRespDTO createStockOut(StockOutReqDTO reqDTO) {
        StockOut stockOut = StockOutAssembler.INSTANCE.stockOutDTOToEntityConvert(reqDTO);
        stockOut.setTenantId(TenantContextHolder.getTenantId());
        StockOut savedStockOut = stockOutRepository.save(stockOut);
        return StockOutAssembler.INSTANCE.stockOutToDTO(savedStockOut);
    }

    /**
     * 根据ID查询销售出库单
     *
     * @param id 出库单ID
     * @return 销售出库单响应DTO
     */
    public StockOutRespDTO getStockOutById(Long id) {
        StockOut stockOut = stockOutRepository.findById(id);
        return StockOutAssembler.INSTANCE.stockOutToDTO(stockOut);
    }

    /**
     * 根据客户ID查询销售出库单列表
     *
     * @param customerId 客户ID
     * @return 销售出库单响应DTO列表
     */
    public List<StockOutRespDTO> getStockOutsByCustomerId(Long customerId) {
        List<StockOut> stockOuts = stockOutRepository.findByCustomerId(customerId);
        return StockOutAssembler.INSTANCE.stockOutsToDTOs(stockOuts);
    }

    /**
     * 根据销售订单ID查询销售出库单列表
     *
     * @param saleOrderId 销售订单ID
     * @return 销售出库单响应DTO列表
     */
    public List<StockOutRespDTO> getStockOutsBySaleOrderId(Long saleOrderId) {
        List<StockOut> stockOuts = stockOutRepository.findBySaleOrderId(saleOrderId);
        return StockOutAssembler.INSTANCE.stockOutsToDTOs(stockOuts);
    }

    /**
     * 根据状态查询销售出库单列表
     *
     * @param status 出库单状态
     * @return 销售出库单响应DTO列表
     */
    public List<StockOutRespDTO> getStockOutsByStatus(Integer status) {
        List<StockOut> stockOuts = stockOutRepository.findByStatus(status);
        return StockOutAssembler.INSTANCE.stockOutsToDTOs(stockOuts);
    }

    /**
     * 更新销售出库单
     *
     * @param reqDTO 销售出库单请求DTO
     * @return 销售出库单响应DTO
     */
    @Transactional(rollbackFor = Exception.class)
    public StockOutRespDTO updateStockOut(StockOutReqDTO reqDTO) {
        StockOut stockOut = StockOutAssembler.INSTANCE.stockOutDTOToEntityConvert(reqDTO);
        stockOut.setTenantId(TenantContextHolder.getTenantId());
        StockOut updatedStockOut = stockOutRepository.save(stockOut);
        return StockOutAssembler.INSTANCE.stockOutToDTO(updatedStockOut);
    }

    /**
     * 删除销售出库单
     *
     * @param id 出库单ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteStockOut(Long id) {
        stockOutRepository.deleteById(id);
    }

    /**
     * 分页查询销售出库单
     * <p>支持按出库单编号（模糊）、客户ID、销售订单ID、仓库ID、状态进行组合查询</p>
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 销售出库单分页结果
     */
    @Transactional(readOnly = true)
    public PageResult<StockOutItemDTO> pageQuery(StockOutPageQueryReqDTO queryReqDTO) {
        // 调用仓储层进行分页查询
        IPage<StockOut> stockOutPage = stockOutRepository.pageQuery(queryReqDTO);

        // 使用MapStruct转换销售出库列表
        List<StockOutItemDTO> itemList = StockOutPageConvert.INSTANCE.stockOutListToItemDTOList(stockOutPage.getRecords());

        return PageResult.of(
                stockOutPage.getTotal(),
                stockOutPage.getPages(),
                (int) stockOutPage.getCurrent(),
                (int) stockOutPage.getSize(),
                itemList
        );
    }
}
