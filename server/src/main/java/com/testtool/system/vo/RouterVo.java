package com.testtool.system.vo;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * 前端动态路由结构（若依风格），由菜单树转换而来。
 *
 * <p>含自引用字段 {@code children}，在 JDK 25 上 Lombok 对自引用泛型生成访问器存在
 * 兼容问题，故手写 getter/setter。
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RouterVo {

    private String name;
    private String path;
    private String component;
    private Meta meta;
    private List<RouterVo> children;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public Meta getMeta() {
        return meta;
    }

    public void setMeta(Meta meta) {
        this.meta = meta;
    }

    public List<RouterVo> getChildren() {
        return children;
    }

    public void setChildren(List<RouterVo> children) {
        this.children = children;
    }

    public static class Meta {
        private String title;
        private String icon;

        public Meta(String title, String icon) {
            this.title = title;
            this.icon = icon;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getIcon() {
            return icon;
        }

        public void setIcon(String icon) {
            this.icon = icon;
        }
    }
}
