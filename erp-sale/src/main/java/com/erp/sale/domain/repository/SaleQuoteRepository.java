package com.erp.sale.domain.repository;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.erp.sale.domain.dto.req.SaleQuotePageQueryReqDTO;
import com.erp.sale.domain.entity.SaleQuote;

import java.util.List;

/**
 * 销售报价仓储接口
 * <p>定义销售报价的数据访问操作规范，由基础设施层实现</p>
 *
 * @author ERP Team
 */
public interface SaleQuoteRepository {
    /**
     * 新增销售报价单
     *
     * @param saleQuote 销售报价实体
     * @return 新增后的销售报价实体
     */
    SaleQuote insert(SaleQuote saleQuote);

    /**
     * 更新销售报价单
     *
     * @param saleQuote 销售报价实体
     * @return 更新后的销售报价实体
     */
    SaleQuote update(SaleQuote saleQuote);

    /**
     * 根据ID删除销售报价单
     *
     * @param id 报价单ID
     */
    void deleteById(Long id);

    /**
     * 根据ID查询销售报价单
     *
     * @param id 报价单ID
     * @return 销售报价实体
     */
    SaleQuote findById(Long id);

    /**
     * 根据客户ID查询销售报价单列表
     *
     * @param customerId 客户ID
     * @return 销售报价实体列表
     */
    List<SaleQuote> findByCustomerId(Long customerId);

    /**
     * 根据租户ID查询销售报价单列表
     *
     * @param tenantId 租户ID
     * @return 销售报价实体列表
     */
    List<SaleQuote> findByTenantId(Long tenantId);

    /**
     * 分页查询销售报价
     * 支持多条件组合查询（报价单编号、客户ID）
     *
     * @param queryReqDTO 分页查询请求参数
     * @return 销售报价分页数据
     */
    IPage<SaleQuote> pageQuery(SaleQuotePageQueryReqDTO queryReqDTO);

    /**
     * 更新报价单状态
     *
     * @param id     报价单ID
     * @param status 新状态
     */
    void updateStatus(Long id, Integer status);
}
