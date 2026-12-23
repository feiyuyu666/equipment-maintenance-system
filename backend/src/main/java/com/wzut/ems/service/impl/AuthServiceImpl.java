package com.wzut.ems.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wzut.ems.common.BusinessException;
import com.wzut.ems.dto.LoginRequest;
import com.wzut.ems.dto.RegisterRequest;
import com.wzut.ems.entity.SysRole;
import com.wzut.ems.entity.SysUser;
import com.wzut.ems.entity.SysUserRole;
import com.wzut.ems.entity.TokenBlacklist;
import com.wzut.ems.mapper.SysPermissionMapper;
import com.wzut.ems.mapper.SysRoleMapper;
import com.wzut.ems.mapper.SysUserMapper;
import com.wzut.ems.mapper.SysUserRoleMapper;
import com.wzut.ems.mapper.TokenBlacklistMapper;
import com.wzut.ems.security.JwtTokenProvider;
import com.wzut.ems.security.LoginUser;
import com.wzut.ems.security.SecurityUtils;
import com.wzut.ems.service.AuthService;
import com.wzut.ems.vo.CurrentUserVO;
import com.wzut.ems.vo.LoginVO;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * 认证业务实现：
 * 1）注册：用户名唯一校验 + BCrypt 加密 + 默认 OPERATOR 角色；
 * 2）登录：统一错误提示，签发 JWT；
 * 3）退出：JWT 加入黑名单，旧令牌立即失效。
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    /** 新用户默认角色编码（最低权限角色） */
    private static final String DEFAULT_ROLE_CODE = "OPERATOR";

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysPermissionMapper permissionMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final TokenBlacklistMapper tokenBlacklistMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginVO register(RegisterRequest request) {
        // 用户名唯一性校验（数据库同时有唯一索引兜底）
        Long exists = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, request.getUsername()));
        if (exists != null && exists > 0) {
            throw new BusinessException(409, "用户名已被注册");
        }

        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        // 密码使用 BCrypt 加盐哈希存储，数据库中不存在明文
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(StringUtils.hasText(request.getNickname())
                ? request.getNickname() : request.getUsername());
        user.setEmail(request.getEmail());
        user.setStatus(1);
        userMapper.insert(user);

        // 新用户默认分配最低权限角色 OPERATOR
        SysRole defaultRole = roleMapper.selectOne(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getCode, DEFAULT_ROLE_CODE));
        if (defaultRole != null) {
            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(defaultRole.getId());
            userRoleMapper.insert(userRole);
        }
        // 注册成功后直接签发令牌，前端可免登录进入系统
        return buildLoginResult(user);
    }

    @Override
    public LoginVO login(LoginRequest request) {
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, request.getUsername()));
        // 用户不存在与密码错误返回同一提示，避免账号枚举
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException(403, "账号已被禁用，请联系管理员");
        }
        // 顺带清理已自然过期的黑名单记录
        tokenBlacklistMapper.deleteExpired(LocalDateTime.now());
        return buildLoginResult(user);
    }

    @Override
    public void logout(String token) {
        if (!StringUtils.hasText(token) || !jwtTokenProvider.validateToken(token)) {
            return;
        }
        Claims claims = jwtTokenProvider.parseToken(token);
        String jti = claims.getId();
        if (!StringUtils.hasText(jti) || tokenBlacklistMapper.countByJti(jti) > 0) {
            return;
        }
        // 将令牌唯一标识写入黑名单，之后携带该 Token 的请求会被判定为未认证（401）
        TokenBlacklist blacklist = new TokenBlacklist();
        blacklist.setJti(jti);
        blacklist.setUserId(Long.valueOf(claims.getSubject()));
        Date expiration = claims.getExpiration();
        blacklist.setExpireAt(LocalDateTime.ofInstant(expiration.toInstant(), ZoneId.systemDefault()));
        tokenBlacklistMapper.insert(blacklist);
    }

    @Override
    public CurrentUserVO currentUser() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        CurrentUserVO vo = new CurrentUserVO();
        vo.setId(loginUser.getUserId());
        vo.setUsername(loginUser.getUsername());
        vo.setNickname(loginUser.getNickname());
        vo.setRoles(loginUser.getRoles());
        vo.setPermissions(loginUser.getPermissions() == null
                ? java.util.List.of() : new java.util.ArrayList<>(loginUser.getPermissions()));
        return vo;
    }

    /**
     * 组装登录结果：JWT + 当前用户角色权限。
     */
    private LoginVO buildLoginResult(SysUser user) {
        String token = jwtTokenProvider.createToken(user.getId(), user.getUsername());
        CurrentUserVO currentUser = new CurrentUserVO();
        currentUser.setId(user.getId());
        currentUser.setUsername(user.getUsername());
        currentUser.setNickname(user.getNickname());
        currentUser.setRoles(roleMapper.selectRoleCodesByUserId(user.getId()));
        currentUser.setPermissions(permissionMapper.selectCodesByUserId(user.getId()));

        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        loginVO.setTokenType("Bearer");
        loginVO.setExpiresIn(jwtTokenProvider.getExpirationSeconds());
        loginVO.setUser(currentUser);
        return loginVO;
    }
}
