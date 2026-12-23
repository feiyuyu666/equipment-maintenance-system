package com.wzut.ems.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Set;

/**
 * Spring Security 的登录用户对象：同时保存用户信息、角色编码与接口权限编码。
 * 权限编码会被转换为 GrantedAuthority，供 @PreAuthorize("hasAuthority('...')") 使用。
 */
@Data
@AllArgsConstructor
public class LoginUser implements UserDetails {

    private Long userId;

    private String username;

    /** BCrypt 密码哈希，仅在认证阶段使用 */
    private String password;

    private String nickname;

    /** 状态：1 启用，0 禁用 */
    private Integer status;

    /** 角色编码列表，如 SUPER_ADMIN */
    private java.util.List<String> roles;

    /** 权限编码集合，如 workorder:approve */
    private Set<String> permissions;

    /**
     * 把权限编码和 ROLE_ 前缀的角色编码都转换成 Spring Security 的权限。
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        Collection<GrantedAuthority> authorities = new ArrayList<>();
        if (permissions != null) {
            permissions.forEach(code -> authorities.add(new SimpleGrantedAuthority(code)));
        }
        if (roles != null) {
            roles.forEach(code -> authorities.add(new SimpleGrantedAuthority("ROLE_" + code)));
        }
        return authorities;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /** 只有 status = 1 的用户才允许登录和访问接口 */
    @Override
    public boolean isEnabled() {
        return status != null && status == 1;
    }
}
