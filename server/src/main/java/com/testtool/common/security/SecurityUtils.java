package com.testtool.common.security;

import com.testtool.common.exception.ServiceException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Set;

/**
 * 安全上下文工具：获取当前登录用户信息。
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static LoginUser getLoginUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof LoginUser loginUser)) {
            throw new ServiceException(401, "未登录或登录已过期");
        }
        return loginUser;
    }

    public static Long getUserId() {
        return getLoginUser().getUserId();
    }

    public static String getUsername() {
        return getLoginUser().getUsername();
    }

    public static Set<String> getRoles() {
        return getLoginUser().getRoles();
    }

    public static boolean hasRole(String roleKey) {
        return getRoles().contains(roleKey);
    }

    /** 是否为管理员（admin 角色拥有全部数据可见权限） */
    public static boolean isAdmin() {
        return hasRole("admin");
    }
}
