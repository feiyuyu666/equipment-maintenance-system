package com.wzut.ems.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wzut.ems.entity.SysUser;
import com.wzut.ems.mapper.SysPermissionMapper;
import com.wzut.ems.mapper.SysRoleMapper;
import com.wzut.ems.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;

/**
 * 用户认证信息加载器：
 * 1）登录时按用户名加载；
 * 2）每次请求解析 JWT 后按用户 ID 重新加载，因此管理员修改角色权限后立即生效。
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysPermissionMapper permissionMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username));
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在");
        }
        return buildLoginUser(user);
    }

    /**
     * 按用户 ID 加载登录用户（JWT 过滤器使用）。
     */
    public LoginUser loadUserById(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在");
        }
        return buildLoginUser(user);
    }

    /**
     * 组装 LoginUser：查询用户角色编码与权限编码。
     */
    private LoginUser buildLoginUser(SysUser user) {
        List<String> roles = roleMapper.selectRoleCodesByUserId(user.getId());
        HashSet<String> permissions = new HashSet<>(permissionMapper.selectCodesByUserId(user.getId()));
        return new LoginUser(user.getId(), user.getUsername(), user.getPassword(),
                user.getNickname(), user.getStatus(), roles, permissions);
    }
}
