package com.testtool.system.vo;

import lombok.Data;

import java.util.Set;

/**
 * 登录后返回的用户信息（含角色、权限标识），供前端鉴权与按钮级权限控制。
 */
@Data
public class UserInfoVo {

    private Long userId;
    private String username;
    private String nickname;
    private String email;
    private Set<String> roles;
    private Set<String> permissions;
}
