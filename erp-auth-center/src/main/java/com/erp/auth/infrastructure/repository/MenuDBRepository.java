package com.erp.auth.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.erp.auth.domain.entity.Menu;
import com.erp.auth.domain.repository.MenuRepository;
import com.erp.auth.infrastructure.convert.MenuPoConvert;
import com.erp.auth.infrastructure.mapper.MenuMapper;
import com.erp.auth.infrastructure.po.MenuPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜单仓储实现
 * <p>基于MyBatis-Plus实现菜单数据的持久化操作</p>
 */
@Repository
@RequiredArgsConstructor
public class MenuDBRepository implements MenuRepository {

    private final MenuMapper menuMapper;

    @Override
    public Menu save(Menu menu) {
        MenuPO po = MenuPoConvert.INSTANCE.menuToPO(menu);
        if (po.getId() == null) {
            menuMapper.insert(po);
        } else {
            menuMapper.updateById(po);
        }
        return MenuPoConvert.INSTANCE.menuPOToEntity(po);
    }

    @Override
    public void deleteById(Long id) {
        menuMapper.deleteById(id);
    }

    @Override
    public Menu findById(Long id) {
        MenuPO po = menuMapper.selectById(id);
        return po != null ? MenuPoConvert.INSTANCE.menuPOToEntity(po) : null;
    }

    @Override
    public List<Menu> findByParentId(Long parentId) {
        QueryWrapper<MenuPO> wrapper = new QueryWrapper<>();
        if (parentId != null) {
            wrapper.eq("parent_id", parentId);
        } else {
            wrapper.isNull("parent_id");
        }
        wrapper.orderByAsc("sort");
        List<MenuPO> pos = menuMapper.selectList(wrapper);
        return pos.stream()
                .map(MenuPoConvert.INSTANCE::menuPOToEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<Menu> findAll() {
        QueryWrapper<MenuPO> wrapper = new QueryWrapper<>();
        wrapper.orderByAsc("sort");
        List<MenuPO> pos = menuMapper.selectList(wrapper);
        return pos.stream().map(MenuPoConvert.INSTANCE::menuPOToEntity).collect(Collectors.toList());
    }

    @Override
    public List<Menu> findByTenantId(Long tenantId) {
        QueryWrapper<MenuPO> wrapper = new QueryWrapper<>();
        wrapper.eq("tenant_id", tenantId);
        wrapper.orderByAsc("sort");
        List<MenuPO> pos = menuMapper.selectList(wrapper);
        return pos.stream().map(MenuPoConvert.INSTANCE::menuPOToEntity).collect(Collectors.toList());
    }
}