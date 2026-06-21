package com.testtool.system.service;

import com.testtool.common.security.SecurityUtils;
import com.testtool.system.domain.SysMenu;
import com.testtool.system.mapper.SysMenuMapper;
import com.testtool.system.vo.RouterVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 菜单服务：根据用户权限构建前端动态路由。
 */
@Service
@RequiredArgsConstructor
public class SysMenuService {

    private final SysMenuMapper menuMapper;

    /** 构建当前用户可见的路由树 */
    public List<RouterVo> buildRouters(Long userId) {
        List<SysMenu> menus = SecurityUtils.isAdmin()
                ? menuMapper.selectAllMenuTree()
                : menuMapper.selectMenuTreeByUserId(userId);
        List<SysMenu> tree = buildMenuTree(menus, 0L);
        return convert(tree);
    }

    private List<SysMenu> buildMenuTree(List<SysMenu> all, Long parentId) {
        List<SysMenu> children = new ArrayList<>();
        for (SysMenu m : all) {
            if (parentId.equals(m.getParentId())) {
                m.setChildren(buildMenuTree(all, m.getId()));
                children.add(m);
            }
        }
        return children;
    }

    private List<RouterVo> convert(List<SysMenu> menus) {
        List<RouterVo> routers = new ArrayList<>();
        for (SysMenu m : menus) {
            RouterVo r = new RouterVo();
            r.setName(StringUtils.capitalize(safePath(m.getPath())));
            r.setPath(m.getPath());
            r.setComponent(m.getComponent());
            r.setMeta(new RouterVo.Meta(m.getMenuName(), m.getIcon()));
            if (m.getChildren() != null && !m.getChildren().isEmpty()) {
                r.setChildren(convert(m.getChildren()));
            }
            routers.add(r);
        }
        return routers;
    }

    private String safePath(String path) {
        return path == null ? "" : path.replace("/", "");
    }
}
