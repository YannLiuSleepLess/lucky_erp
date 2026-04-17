package com.erp.auth.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.erp.auth.domain.entity.Tenant;
import com.erp.auth.domain.entity.valueobject.TenantUserValidationResult;
import com.erp.auth.domain.repository.TenantRepository;
import com.erp.auth.infrastructure.convert.TenantPoConvert;
import com.erp.auth.infrastructure.mapper.TenantMapper;
import com.erp.auth.infrastructure.po.TenantPO;
import com.erp.common.exception.BusinessException;
import com.erp.common.exception.ErrorCodeEnum;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 租户仓储实现
 * <p>基于MyBatis-Plus实现租户数据的持久化操作</p>
 */
@Repository
@RequiredArgsConstructor
public class TenantDBRepository implements TenantRepository {

    private static final Logger logger = LoggerFactory.getLogger(TenantDBRepository.class);

    private final TenantMapper tenantMapper;

    @Override
    public Tenant save(Tenant tenant) {
        try {
            logger.info("保存租户: {}", tenant);
            TenantPO po = TenantPoConvert.INSTANCE.entityToPo(tenant);
            if (po.getId() == null) {
                tenantMapper.insert(po);
                logger.info("新增租户成功，ID: {}", po.getId());
            } else {
                tenantMapper.updateById(po);
                logger.info("更新租户成功，ID: {}", po.getId());
            }
            return TenantPoConvert.INSTANCE.poToEntity(po);
        } catch (DataAccessException e) {
            logger.error("保存租户失败, tenantId: {}", tenant.getId(), e);
            throw new BusinessException(ErrorCodeEnum.DATABASE_ERROR.getCode(), "保存租户失败");
        }
    }

    @Override
    public void deleteById(Long id) {
        try {
            logger.info("删除租户，ID: {}", id);
            tenantMapper.deleteById(id);
            logger.info("删除租户成功，ID: {}", id);
        } catch (DataAccessException e) {
            logger.error("删除租户失败，ID: {}", id, e);
            throw new BusinessException(ErrorCodeEnum.DATABASE_ERROR.getCode(), "删除租户失败");
        }
    }

    @Override
    public Tenant findById(Long id) {
        try {
            logger.info("根据ID查找租户，ID: {}", id);
            TenantPO po = tenantMapper.selectById(id);
            Tenant tenant = po != null ? TenantPoConvert.INSTANCE.poToEntity(po) : null;
            logger.info("查找租户结果: {}", tenant);
            return tenant;
        } catch (DataAccessException e) {
            logger.error("查找租户失败，ID: {}", id, e);
            throw new BusinessException(ErrorCodeEnum.DATABASE_ERROR.getCode(), "查找租户失败");
        }
    }

    @Override
    public Tenant findByCode(String code) {
        try {
            logger.info("根据代码查找租户，代码: {}", code);
            TenantPO po = tenantMapper.selectByCode(code);
            Tenant tenant = po != null ? TenantPoConvert.INSTANCE.poToEntity(po) : null;
            logger.info("查找租户结果: {}", tenant);
            return tenant;
        } catch (DataAccessException e) {
            logger.error("查找租户失败，代码: {}", code, e);
            throw new BusinessException(ErrorCodeEnum.DATABASE_ERROR.getCode(), "查找租户失败");
        }
    }

    @Override
    public Tenant findByCustomId(String tenantCustomId) {
        try {
            logger.info("根据自定义ID查找租户，自定义ID: {}", tenantCustomId);
            TenantPO po = tenantMapper.selectByCustomId(tenantCustomId);
            Tenant tenant = po != null ? TenantPoConvert.INSTANCE.poToEntity(po) : null;
            logger.info("查找租户结果: {}", tenant);
            return tenant;
        } catch (DataAccessException e) {
            logger.error("查找租户失败，自定义ID: {}", tenantCustomId, e);
            throw new BusinessException(ErrorCodeEnum.DATABASE_ERROR.getCode(), "查找租户失败");
        }
    }

    @Override
    public List<Tenant> findByStatus(Integer status) {
        try {
            logger.info("根据状态查找租户，状态: {}", status);
            LambdaQueryWrapper<TenantPO> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(TenantPO::getStatus, status);
            List<TenantPO> pos = tenantMapper.selectList(wrapper);
            List<Tenant> tenants = pos.stream().map(TenantPoConvert.INSTANCE::poToEntity).collect(Collectors.toList());
            logger.info("查找租户数量: {}", tenants.size());
            return tenants;
        } catch (DataAccessException e) {
            logger.error("查找租户失败，状态: {}", status, e);
            throw new BusinessException(ErrorCodeEnum.DATABASE_ERROR.getCode(), "查找租户失败");
        }
    }

    @Override
    public List<Tenant> findAll() {
        try {
            logger.info("查找所有租户");
            List<TenantPO> pos = tenantMapper.selectList(null);
            List<Tenant> tenants = pos.stream().map(TenantPoConvert.INSTANCE::poToEntity).collect(Collectors.toList());
            logger.info("查找租户数量: {}", tenants.size());
            return tenants;
        } catch (DataAccessException e) {
            logger.error("查找所有租户失败", e);
            throw new BusinessException(ErrorCodeEnum.DATABASE_ERROR.getCode(), "查找所有租户失败");
        }
    }

    @Override
    public TenantUserValidationResult validateTenantAndUser(Long userId, Long tenantId) {
        logger.debug("联合验证租户和用户 - userId: {}, tenantId: {}", userId, tenantId);

        try {
            TenantUserValidationResult result = tenantMapper.selectTenantUserJoint(userId, tenantId);

            if (result == null) {
                logger.warn("联合验证失败：用户不存在或不属于该租户 - userId: {}, tenantId: {}",
                        userId, tenantId);
                return null;
            }

            logger.debug("联合验证成功 - userId: {}, tenantId: {}, tenantStatus: {}, userStatus: {}",
                    result.getUserId(), result.getTenantId(),
                    result.getTenantStatus(), result.getUserStatus());

            return result;

        } catch (DataAccessException e) {
            logger.error("联合验证异常 - userId: {}, tenantId: {}", userId, tenantId, e);
            throw new BusinessException(ErrorCodeEnum.DATABASE_ERROR.getCode(), "租户和用户验证失败");
        }
    }
}
