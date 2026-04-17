package com.erp.purchase.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.common.tenant.TenantContextHolder;
import com.erp.purchase.application.dto.req.PurchaseApplyPageQueryReqDTO;
import com.erp.purchase.domain.entity.PurchaseApply;
import com.erp.purchase.domain.repository.PurchaseApplyRepository;
import com.erp.purchase.infrastructure.convert.PurchaseApplyPoConvert;
import com.erp.purchase.infrastructure.mapper.PurchaseApplyItemMapper;
import com.erp.purchase.infrastructure.mapper.PurchaseApplyMapper;
import com.erp.purchase.infrastructure.po.PurchaseApplyItemPO;
import com.erp.purchase.infrastructure.po.PurchaseApplyPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 采购申请仓储实现
 * <p>基于MyBatis-Plus实现采购申请数据的持久化操作</p>
 */
@Repository
@RequiredArgsConstructor
public class PurchaseApplyDBRepository implements PurchaseApplyRepository {

    private final PurchaseApplyMapper purchaseApplyMapper;
    private final PurchaseApplyItemMapper purchaseApplyItemMapper;

    @Transactional
    @Override
    public PurchaseApply save(PurchaseApply purchaseApply) {
        PurchaseApplyPO purchaseApplyPO = PurchaseApplyPoConvert.INSTANCE.purchaseApplyToPO(purchaseApply);
        purchaseApplyMapper.insert(purchaseApplyPO);

        // 保存明细项
        if (purchaseApply.getItems() != null && !purchaseApply.getItems().isEmpty()) {
            List<PurchaseApplyItemPO> itemPOs = PurchaseApplyPoConvert.INSTANCE.purchaseApplyItemsToPOs(purchaseApply);
            for (PurchaseApplyItemPO itemPO : itemPOs) {
                itemPO.setPurchaseApplyId(purchaseApplyPO.getId());
                purchaseApplyItemMapper.insert(itemPO);
            }
        }

        return findById(purchaseApplyPO.getId());
    }

    @Transactional
    @Override
    public void update(PurchaseApply purchaseApply) {
        PurchaseApplyPO purchaseApplyPO = PurchaseApplyPoConvert.INSTANCE.purchaseApplyToPO(purchaseApply);
        purchaseApplyMapper.updateById(purchaseApplyPO);

        // 处理明细项：先删除旧的，再插入新的
        LambdaQueryWrapper<PurchaseApplyItemPO> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(PurchaseApplyItemPO::getPurchaseApplyId, purchaseApplyPO.getId());
        purchaseApplyItemMapper.delete(deleteWrapper);

        if (purchaseApply.getItems() != null && !purchaseApply.getItems().isEmpty()) {
            List<PurchaseApplyItemPO> itemPOs = PurchaseApplyPoConvert.INSTANCE.purchaseApplyItemsToPOs(purchaseApply);
            for (PurchaseApplyItemPO itemPO : itemPOs) {
                itemPO.setId(null); // 清除ID，作为新记录插入
                itemPO.setPurchaseApplyId(purchaseApplyPO.getId());
                purchaseApplyItemMapper.insert(itemPO);
            }
        }
    }

    @Transactional
    @Override
    public void deleteById(Long id) {
        purchaseApplyMapper.deleteById(id);
        LambdaQueryWrapper<PurchaseApplyItemPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurchaseApplyItemPO::getPurchaseApplyId, id);
        purchaseApplyItemMapper.delete(wrapper);
    }

    @Override
    public PurchaseApply findById(Long id) {
        LambdaQueryWrapper<PurchaseApplyPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurchaseApplyPO::getId, id);
        wrapper.eq(PurchaseApplyPO::getTenantId, TenantContextHolder.getTenantId());
        PurchaseApplyPO purchaseApplyPO = purchaseApplyMapper.selectOne(wrapper);
        if (purchaseApplyPO == null) {
            return null;
        }
        List<PurchaseApplyItemPO> itemPOs = purchaseApplyItemMapper.selectByPurchaseApplyId(id);
        return PurchaseApplyPoConvert.INSTANCE.purchaseApplyPOToEntity(purchaseApplyPO, itemPOs);
    }

    @Override
    public List<PurchaseApply> findByApplicant(String applicant) {
        LambdaQueryWrapper<PurchaseApplyPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurchaseApplyPO::getApplicant, applicant);
        wrapper.eq(PurchaseApplyPO::getTenantId, TenantContextHolder.getTenantId());
        List<PurchaseApplyPO> purchaseApplyPOs = purchaseApplyMapper.selectList(wrapper);
        return purchaseApplyPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public List<PurchaseApply> findByAuditStatus(Integer auditStatus) {
        LambdaQueryWrapper<PurchaseApplyPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurchaseApplyPO::getAuditStatus, auditStatus);
        wrapper.eq(PurchaseApplyPO::getTenantId, TenantContextHolder.getTenantId());
        List<PurchaseApplyPO> purchaseApplyPOs = purchaseApplyMapper.selectList(wrapper);
        return purchaseApplyPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public List<PurchaseApply> findByTenantId(Long tenantId) {
        LambdaQueryWrapper<PurchaseApplyPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurchaseApplyPO::getTenantId, tenantId);
        List<PurchaseApplyPO> purchaseApplyPOs = purchaseApplyMapper.selectList(wrapper);
        return purchaseApplyPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public List<PurchaseApply> findAll() {
        LambdaQueryWrapper<PurchaseApplyPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurchaseApplyPO::getTenantId, TenantContextHolder.getTenantId());
        List<PurchaseApplyPO> purchaseApplyPOs = purchaseApplyMapper.selectList(wrapper);
        return purchaseApplyPOs.stream().map(po -> findById(po.getId())).toList();
    }

    @Override
    public PurchaseApply findByApplyNo(String applyNo) {
        LambdaQueryWrapper<PurchaseApplyPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurchaseApplyPO::getApplyNo, applyNo);
        wrapper.eq(PurchaseApplyPO::getTenantId, TenantContextHolder.getTenantId());
        PurchaseApplyPO purchaseApplyPO = purchaseApplyMapper.selectOne(wrapper);
        if (purchaseApplyPO == null) {
            return null;
        }
        List<PurchaseApplyItemPO> itemPOs = purchaseApplyItemMapper.selectByPurchaseApplyId(purchaseApplyPO.getId());
        return PurchaseApplyPoConvert.INSTANCE.purchaseApplyPOToEntity(purchaseApplyPO, itemPOs);
    }

    @Override
    public IPage<PurchaseApplyPO> pageQuery(PurchaseApplyPageQueryReqDTO queryReqDTO) {
        // 创建分页对象
        Page<PurchaseApplyPO> page = new Page<>(queryReqDTO.getPageNum(), queryReqDTO.getPageSize());

        // 构建查询条件
        LambdaQueryWrapper<PurchaseApplyPO> wrapper = new LambdaQueryWrapper<>();

        // 申请单号模糊查询
        if (StringUtils.hasText(queryReqDTO.getApplyNo())) {
            wrapper.like(PurchaseApplyPO::getApplyNo, queryReqDTO.getApplyNo());
        }

        // 申请人模糊查询
        if (StringUtils.hasText(queryReqDTO.getApplicant())) {
            wrapper.like(PurchaseApplyPO::getApplicant, queryReqDTO.getApplicant());
        }

        // 审核状态精确匹配
        if (queryReqDTO.getAuditStatus() != null) {
            wrapper.eq(PurchaseApplyPO::getAuditStatus, queryReqDTO.getAuditStatus());
        }

        // 租户隔离
        wrapper.eq(PurchaseApplyPO::getTenantId, TenantContextHolder.getTenantId());

        // 应用排序
        applySorting(wrapper, queryReqDTO.getOrderBy(), queryReqDTO.getOrderDirection());

        // 执行分页查询并返回PO分页结果
        return purchaseApplyMapper.selectPage(page, wrapper);
    }

    /**
     * 应用排序条件
     *
     * @param wrapper        查询包装器
     * @param orderBy        排序字段
     * @param orderDirection 排序方向
     */
    private void applySorting(LambdaQueryWrapper<PurchaseApplyPO> wrapper, String orderBy, String orderDirection) {
        // 默认按创建时间倒序
        if (!StringUtils.hasText(orderBy)) {
            orderBy = "createTime";
        }
        if (!StringUtils.hasText(orderDirection)) {
            orderDirection = "DESC";
        }

        // 根据排序字段应用排序
        boolean isAsc = "ASC".equalsIgnoreCase(orderDirection);
        switch (orderBy) {
            case "createTime":
                if (isAsc) {
                    wrapper.orderByAsc(PurchaseApplyPO::getCreateTime);
                } else {
                    wrapper.orderByDesc(PurchaseApplyPO::getCreateTime);
                }
                break;
            case "updateTime":
                if (isAsc) {
                    wrapper.orderByAsc(PurchaseApplyPO::getUpdateTime);
                } else {
                    wrapper.orderByDesc(PurchaseApplyPO::getUpdateTime);
                }
                break;
            case "applyDate":
                if (isAsc) {
                    wrapper.orderByAsc(PurchaseApplyPO::getApplyDate);
                } else {
                    wrapper.orderByDesc(PurchaseApplyPO::getApplyDate);
                }
                break;
            default:
                wrapper.orderByDesc(PurchaseApplyPO::getCreateTime);
                break;
        }
    }
}
