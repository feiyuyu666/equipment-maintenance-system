package com.wzut.ems.service;

import com.wzut.ems.dto.LoginRequest;
import com.wzut.ems.dto.RegisterRequest;
import com.wzut.ems.vo.CurrentUserVO;
import com.wzut.ems.vo.LoginVO;

/**
 * 认证业务接口：注册、登录、退出登录、获取当前用户信息。
 */
public interface AuthService {

    /** 注册并自动登录，默认分配最低权限角色 OPERATOR */
    LoginVO register(RegisterRequest request);

    /** 登录，成功后返回 JWT 令牌 */
    LoginVO login(LoginRequest request);

    /** 退出登录：把当前令牌加入黑名单，立即失效 */
    void logout(String token);

    /** 查询当前登录用户的角色与权限 */
    CurrentUserVO currentUser();
}
