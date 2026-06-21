package com.testtool.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.testtool.common.core.BaseEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * 菜单 / 路由。前端据此动态生成左侧菜单与路由表（若依风格）。
 *
 * <p>注意：本类含自引用字段 {@code children}，在 JDK 25 上 Lombok 对自引用泛型
 * 生成访问器存在兼容问题，故此类手写 getter/setter，不使用 Lombok。
 */
@TableName("sys_menu")
public class SysMenu extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long parentId;

    private String menuName;

    /** 菜单类型：M=目录 C=菜单 F=按钮 */
    private String menuType;

    /** 前端路由 path */
    private String path;

    /** 前端组件路径 */
    private String component;

    /** 权限标识，如 quicklink:link:list */
    private String perms;

    private String icon;

    private Integer sort;

    private String visible;

    /** 子菜单（构建树时使用，非数据库字段） */
    @TableField(exist = false)
    private List<SysMenu> children = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public String getMenuName() {
        return menuName;
    }

    public void setMenuName(String menuName) {
        this.menuName = menuName;
    }

    public String getMenuType() {
        return menuType;
    }

    public void setMenuType(String menuType) {
        this.menuType = menuType;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getComponent() {
        return component;
    }

    public void setComponent(String component) {
        this.component = component;
    }

    public String getPerms() {
        return perms;
    }

    public void setPerms(String perms) {
        this.perms = perms;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    public String getVisible() {
        return visible;
    }

    public void setVisible(String visible) {
        this.visible = visible;
    }

    public List<SysMenu> getChildren() {
        return children;
    }

    public void setChildren(List<SysMenu> children) {
        this.children = children;
    }
}
