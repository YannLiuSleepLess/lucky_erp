package com.erp.auth.application.service;

import com.erp.auth.application.assembler.MenuConvert;
import com.erp.auth.application.dto.MenuDTO;
import com.erp.auth.domain.entity.Menu;
import com.erp.auth.domain.repository.MenuRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜单应用服务
 * 负责菜单管理的业务流程编排
 *
 * @author ERP Team
 */
@Service
@RequiredArgsConstructor
public class MenuAppService {

    private final MenuRepository menuRepository;

    /**
     * 保存菜单信息
     *
     * @param dto 菜单数据传输对象
     * @return 保存后的菜单数据传输对象
     */
    public MenuDTO save(MenuDTO dto) {
        Menu menu = MenuConvert.INSTANCE.menuDTOToEntityConvert(dto);
        menu = menuRepository.save(menu);
        return MenuConvert.INSTANCE.menuToDTO(menu);
    }

    /**
     * 根据ID删除菜单
     *
     * @param id 菜单ID
     */
    public void deleteById(Long id) {
        menuRepository.deleteById(id);
    }

    /**
     * 根据ID查询菜单信息
     *
     * @param id 菜单ID
     * @return 菜单数据传输对象，不存在则返回null
     */
    public MenuDTO findById(Long id) {
        Menu menu = menuRepository.findById(id);
        return menu != null ? MenuConvert.INSTANCE.menuToDTO(menu) : null;
    }

    /**
     * 根据父菜单ID查询子菜单列表
     *
     * @param parentId 父菜单ID
     * @return 子菜单数据传输对象列表
     */
    public List<MenuDTO> findByParentId(Long parentId) {
        List<Menu> menus = menuRepository.findByParentId(parentId);
        return menus.stream().map(MenuConvert.INSTANCE::menuToDTO).collect(Collectors.toList());
    }

    /**
     * 查询所有菜单列表
     *
     * @return 菜单数据传输对象列表
     */
    public List<MenuDTO> findAll() {
        List<Menu> menus = menuRepository.findAll();
        return menus.stream().map(MenuConvert.INSTANCE::menuToDTO).collect(Collectors.toList());
    }

    /**
     * 根据租户ID查询菜单列表
     *
     * @param tenantId 租户ID
     * @return 菜单数据传输对象列表
     */
    public List<MenuDTO> findByTenantId(Long tenantId) {
        List<Menu> menus = menuRepository.findByTenantId(tenantId);
        return menus.stream().map(MenuConvert.INSTANCE::menuToDTO).collect(Collectors.toList());
    }
}
