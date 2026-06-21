package com.testtool.system.service;

import com.testtool.common.exception.ServiceException;
import com.testtool.common.security.JwtTokenService;
import com.testtool.common.security.LoginUser;
import com.testtool.common.security.SecurityUtils;
import com.testtool.system.domain.SysUser;
import com.testtool.system.dto.LoginBody;
import com.testtool.system.mapper.SysMenuMapper;
import com.testtool.system.vo.UserInfoVo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.HashSet;

/**
 * 登录认证服务：校验账密、签发 token、返回用户信息。
 */
@Service
@RequiredArgsConstructor
public class SysAuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;
    private final SysMenuMapper menuMapper;

    /** 登录，返回 JWT */
    public String login(LoginBody body) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(body.getUsername(), body.getPassword()));
        } catch (BadCredentialsException e) {
            throw new ServiceException("用户名或密码错误");
        }
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        return jwtTokenService.createToken(loginUser.getUserId());
    }

    /** 当前登录用户信息 */
    public UserInfoVo getInfo() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser user = loginUser.getUser();
        UserInfoVo vo = new UserInfoVo();
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setEmail(user.getEmail());
        vo.setRoles(loginUser.getRoles());
        vo.setPermissions(new HashSet<>(menuMapper.selectPermsByUserId(user.getId())));
        return vo;
    }
}
