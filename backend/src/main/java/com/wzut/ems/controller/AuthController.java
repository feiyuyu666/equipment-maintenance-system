package com.wzut.ems.controller;

import com.wzut.ems.common.Result;
import com.wzut.ems.dto.LoginRequest;
import com.wzut.ems.dto.RegisterRequest;
import com.wzut.ems.security.JwtAuthenticationFilter;
import com.wzut.ems.service.AuthService;
import com.wzut.ems.vo.CurrentUserVO;
import com.wzut.ems.vo.LoginVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口：注册、登录、退出登录、当前用户信息。
 * 登录与注册由 SecurityConfig 放行，其余接口需要携带 JWT。
 */
@Tag(name = "01-认证管理", description = "注册、登录、退出登录、当前用户权限")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "注册", description = "用户名唯一，密码 6-32 位且包含字母和数字；注册成功自动登录，默认分配 OPERATOR 角色")
    @PostMapping("/register")
    public Result<LoginVO> register(@Valid @RequestBody RegisterRequest request) {
        return Result.success("注册成功", authService.register(request));
    }

    @Operation(summary = "登录", description = "登录失败统一提示“用户名或密码错误”")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginRequest request) {
        return Result.success("登录成功", authService.login(request));
    }

    @Operation(summary = "退出登录", description = "服务端将当前 JWT 加入黑名单，旧 Token 再次调用接口返回 401")
    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest servletRequest) {
        authService.logout(JwtAuthenticationFilter.resolveToken(servletRequest));
        return Result.success("退出登录成功", null);
    }

    @Operation(summary = "获取当前登录用户", description = "返回当前用户的角色编码与权限编码列表")
    @GetMapping("/me")
    public Result<CurrentUserVO> me() {
        return Result.success(authService.currentUser());
    }
}
