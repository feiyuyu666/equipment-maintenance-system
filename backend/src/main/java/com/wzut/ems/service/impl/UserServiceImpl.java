package com.wzut.ems.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wzut.ems.common.BusinessException;
import com.wzut.ems.common.PageResult;
import com.wzut.ems.dto.UserCreateRequest;
import com.wzut.ems.dto.UserQuery;
import com.wzut.ems.dto.UserUpdateRequest;
import com.wzut.ems.entity.SysRole;
import com.wzut.ems.entity.SysUser;
import com.wzut.ems.entity.SysUserRole;
import com.wzut.ems.mapper.SysRoleMapper;
import com.wzut.ems.mapper.SysUserMapper;
import com.wzut.ems.mapper.SysUserRoleMapper;
import com.wzut.ems.security.SecurityUtils;
import com.wzut.ems.service.UserService;
import com.wzut.ems.vo.RoleSimpleVO;
import com.wzut.ems.vo.UserRoleRow;
import com.wzut.ems.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户管理业务实现：分页查询、增删改、启用禁用、分配角色。
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private static final String DEFAULT_ROLE_CODE = "OPERATOR";

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public PageResult<UserVO> page(UserQuery query) {
        Page<UserVO> page = new Page<>(query.getPage(), query.getSize());
        IPage<UserVO> result = userMapper.selectUserPage(page, query.getKeyword(),
                query.getStatus(), query.getRoleCode());
        List<UserVO> records = result.getRecords();
        // 批量填充角色，避免循环查库
        if (!records.isEmpty()) {
            List<Long> userIds = records.stream().map(UserVO::getId).collect(Collectors.toList());
            Map<Long, List<RoleSimpleVO>> roleMap = new HashMap<>();
            for (UserRoleRow row : roleMapper.selectUserRoleRows(userIds)) {
                RoleSimpleVO role = new RoleSimpleVO();
                role.setId(row.getRoleId());
                role.setCode(row.getRoleCode());
                role.setName(row.getRoleName());
                roleMap.computeIfAbsent(row.getUserId(), k -> new ArrayList<>()).add(role);
            }
            records.forEach(user -> user.setRoles(roleMap.getOrDefault(user.getId(), List.of())));
        }
        return PageResult.of(result.getCurrent(), result.getSize(), result.getTotal(), records);
    }

    @Override
    public UserVO getById(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return toVO(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVO create(UserCreateRequest request) {
        Long exists = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, request.getUsername()));
        if (exists != null && exists > 0) {
            throw new BusinessException(409, "用户名已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(StringUtils.hasText(request.getNickname())
                ? request.getNickname() : request.getUsername());
        user.setEmail(request.getEmail());
        user.setStatus(request.getStatus() == null ? 1 : request.getStatus());
        userMapper.insert(user);

        // 未选择角色时分配默认角色 OPERATOR
        List<Long> roleIds = request.getRoleIds();
        if (roleIds == null || roleIds.isEmpty()) {
            SysRole defaultRole = roleMapper.selectOne(new LambdaQueryWrapper<SysRole>()
                    .eq(SysRole::getCode, DEFAULT_ROLE_CODE));
            roleIds = defaultRole == null ? List.of() : List.of(defaultRole.getId());
        }
        saveUserRoles(user.getId(), roleIds);
        return toVO(user);
    }

    @Override
    public UserVO update(Long id, UserUpdateRequest request) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        // 防止管理员误把自己禁用，导致无法继续管理系统
        if (request.getStatus() != null && request.getStatus() == 0
                && id.equals(SecurityUtils.getUserId())) {
            throw new BusinessException(400, "不能禁用当前登录账号");
        }
        if (request.getNickname() != null) {
            user.setNickname(request.getNickname());
        }
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }
        if (request.getStatus() != null) {
            user.setStatus(request.getStatus());
        }
        userMapper.updateById(user);
        return toVO(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        if (id.equals(SecurityUtils.getUserId())) {
            throw new BusinessException(400, "不能删除当前登录账号");
        }
        // 超级管理员账号受保护，避免误删导致系统无人可管理
        boolean isSuperAdmin = roleMapper.selectRoleCodesByUserId(id).contains(SecurityUtils.ROLE_SUPER_ADMIN);
        if (isSuperAdmin) {
            throw new BusinessException(400, "不能删除超级管理员账号");
        }
        userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, id));
        userMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRoles(Long id, List<Long> roleIds) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        List<SysRole> roles = roleMapper.selectBatchIds(new HashSet<>(roleIds));
        if (roles.size() != new HashSet<>(roleIds).size()) {
            throw new BusinessException(400, "存在不合法的角色 ID");
        }
        // 不允许把自己降级为非超级管理员，防止演示时把自己锁在系统外
        if (id.equals(SecurityUtils.getUserId())
                && roles.stream().noneMatch(role -> SecurityUtils.ROLE_SUPER_ADMIN.equals(role.getCode()))) {
            throw new BusinessException(400, "不能移除当前账号的超级管理员角色");
        }
        saveUserRoles(id, roleIds);
    }

    /** 重建用户-角色关系 */
    private void saveUserRoles(Long userId, List<Long> roleIds) {
        userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId));
        Set<Long> distinctIds = new HashSet<>(roleIds);
        for (Long roleId : distinctIds) {
            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(userId);
            userRole.setRoleId(roleId);
            userRoleMapper.insert(userRole);
        }
    }

    /** 实体转 VO（不包含密码） */
    private UserVO toVO(SysUser user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setEmail(user.getEmail());
        vo.setStatus(user.getStatus());
        vo.setCreatedAt(user.getCreatedAt());
        List<RoleSimpleVO> roles = roleMapper.selectByUserId(user.getId()).stream()
                .map(role -> {
                    RoleSimpleVO simple = new RoleSimpleVO();
                    simple.setId(role.getId());
                    simple.setCode(role.getCode());
                    simple.setName(role.getName());
                    return simple;
                }).collect(Collectors.toList());
        vo.setRoles(roles);
        return vo;
    }
}
