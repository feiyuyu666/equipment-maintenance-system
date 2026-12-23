package com.wzut.ems.security;

import com.wzut.ems.common.BusinessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 安全上下文工具类：在 Service 中获取当前登录用户、判断角色。
 */
public final class SecurityUtils {

    /** 超级管理员角色编码 */
    public static final String ROLE_SUPER_ADMIN = "SUPER_ADMIN";

    private SecurityUtils() {
    }

    /** 获取当前登录用户，未登录时抛出 401 业务异常 */
    public static LoginUser getLoginUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser loginUser) {
            return loginUser;
        }
        throw new BusinessException(401, "未登录或登录已过期");
    }

    /** 获取当前登录用户 ID */
    public static Long getUserId() {
        return getLoginUser().getUserId();
    }

    /** 当前用户是否超级管理员 */
    public static boolean isSuperAdmin() {
        LoginUser loginUser = getLoginUser();
        return loginUser.getRoles() != null && loginUser.getRoles().contains(ROLE_SUPER_ADMIN);
    }
}
