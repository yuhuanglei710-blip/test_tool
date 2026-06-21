package com.testtool.system.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.testtool.common.security.LoginUser;
import com.testtool.system.domain.SysUser;
import com.testtool.system.mapper.SysRoleMapper;
import com.testtool.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

/**
 * 加载登录用户及其角色。既供登录认证（UserDetailsService），也供 JWT 过滤器按 id 加载。
 */
@Service
@RequiredArgsConstructor
public class SysLoginUserService implements UserDetailsService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;

    @Override
    public LoginUser loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser user = userMapper.selectOne(
                Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, username));
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在");
        }
        return buildLoginUser(user);
    }

    public LoginUser loadByUserId(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            return null;
        }
        return buildLoginUser(user);
    }

    private LoginUser buildLoginUser(SysUser user) {
        Set<String> roles = new HashSet<>(roleMapper.selectRoleKeysByUserId(user.getId()));
        return new LoginUser(user, roles);
    }
}
