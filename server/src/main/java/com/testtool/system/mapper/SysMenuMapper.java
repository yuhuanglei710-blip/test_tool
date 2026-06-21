package com.testtool.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.testtool.system.domain.SysMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysMenuMapper extends BaseMapper<SysMenu> {

    /** 查询某用户可见的菜单（去重，按 sort 排序） */
    @Select("""
            SELECT DISTINCT m.* FROM sys_menu m
            JOIN sys_role_menu rm ON rm.menu_id = m.id
            JOIN sys_user_role ur ON ur.role_id = rm.role_id
            WHERE ur.user_id = #{userId} AND m.menu_type IN ('M','C') AND m.visible = '0'
            ORDER BY m.parent_id, m.sort
            """)
    List<SysMenu> selectMenuTreeByUserId(Long userId);

    /** 查询全部菜单（管理员） */
    @Select("""
            SELECT * FROM sys_menu
            WHERE menu_type IN ('M','C') AND visible = '0'
            ORDER BY parent_id, sort
            """)
    List<SysMenu> selectAllMenuTree();

    /** 查询某用户的权限标识集合 */
    @Select("""
            SELECT DISTINCT m.perms FROM sys_menu m
            JOIN sys_role_menu rm ON rm.menu_id = m.id
            JOIN sys_user_role ur ON ur.role_id = rm.role_id
            WHERE ur.user_id = #{userId} AND m.perms IS NOT NULL AND m.perms <> ''
            """)
    List<String> selectPermsByUserId(Long userId);
}
