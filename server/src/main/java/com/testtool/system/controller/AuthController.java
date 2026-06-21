package com.testtool.system.controller;

import com.testtool.common.core.R;
import com.testtool.common.security.SecurityUtils;
import com.testtool.system.dto.LoginBody;
import com.testtool.system.service.SysAuthService;
import com.testtool.system.service.SysMenuService;
import com.testtool.system.vo.RouterVo;
import com.testtool.system.vo.UserInfoVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 认证相关接口：登录、用户信息、动态路由、登出。
 */
@Tag(name = "认证管理")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final SysAuthService authService;
    private final SysMenuService menuService;

    @Operation(summary = "登录")
    @PostMapping("/login")
    public R<Map<String, String>> login(@Valid @RequestBody LoginBody body) {
        String token = authService.login(body);
        return R.ok(Map.of("token", token));
    }

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/getInfo")
    public R<UserInfoVo> getInfo() {
        return R.ok(authService.getInfo());
    }

    @Operation(summary = "获取动态路由")
    @GetMapping("/getRouters")
    public R<List<RouterVo>> getRouters() {
        return R.ok(menuService.buildRouters(SecurityUtils.getUserId()));
    }

    @Operation(summary = "登出")
    @PostMapping("/logout")
    public R<Void> logout() {
        // 无状态 JWT：前端清除 token 即可。此处预留服务端黑名单扩展位。
        return R.ok();
    }
}
