package com.wzut.ems.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wzut.ems.common.BusinessException;
import com.wzut.ems.dto.RoleSaveRequest;
import com.wzut.ems.entity.SysPermission;
import com.wzut.ems.entity.SysRole;
import com.wzut.ems.entity.SysRolePermission;
import com.wzut.ems.entity.SysUserRole;
import com.wzut.ems.mapper.SysPermissionMapper;
import com.wzut.ems.mapper.SysRoleMapper;
import com.wzut.ems.mapper.SysRolePermissionMapper;
import com.wzut.ems.mapper.SysUserRoleMapper;
import com.wzut.ems.security.SecurityUtils;
import com.wzut.ems.service.RoleService;
import com.wzut.ems.vo.PermissionVO;
import com.wzut.ems.vo.RoleVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 角色与权限管理实现。
 * 修改角色权限后会重建 sys_role_permission 关系，用户下一次请求即按新权限校验。
 */
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    /** 系统内置角色，不允许删除或修改编码 */
    private static final Set<String> BUILT_IN_ROLES =
            Set.of("SUPER_ADMIN", "OPS_MANAGER", "TECHNICIAN", "OPERATOR");

    private final SysRoleMapper roleMapper;
    private final SysPermissionMapper permissionMapper;
    private final SysRolePermissionMapper rolePermissionMapper;
    private final SysUserRoleMapper userRoleMapper;

    @Override
    public List<RoleVO> list() {
        return roleMapper.selectList(new LambdaQueryWrapper<SysRole>().orderByAsc(SysRole::getId))
                .stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    @Override
    public RoleVO create(RoleSaveRequest request) {
        Long exists = roleMapper.selectCount(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getCode, request.getCode()));
        if (exists != null && exists > 0) {
            throw new BusinessException(409, "角色编码已存在");
        }
        SysRole role = new SysRole();
        role.setCode(request.getCode());
        role.setName(request.getName());
        role.setDescription(request.getDescription());
        roleMapper.insert(role);
        return toVO(role);
    }

    @Override
    public RoleVO update(Long id, RoleSaveRequest request) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException(404, "角色不存在");
        }
        // 内置角色编码被代码逻辑引用，禁止修改编码
        if (BUILT_IN_ROLES.contains(role.getCode()) && !role.getCode().equals(request.getCode())) {
            throw new BusinessException(400, "内置角色的编码不允许修改");
        }
        if (!role.getCode().equals(request.getCode())) {
            Long exists = roleMapper.selectCount(new LambdaQueryWrapper<SysRole>()
                    .eq(SysRole::getCode, request.getCode())
                    .ne(SysRole::getId, id));
            if (exists != null && exists > 0) {
                throw new BusinessException(409, "角色编码已存在");
            }
            role.setCode(request.getCode());
        }
        role.setName(request.getName());
        role.setDescription(request.getDescription());
        roleMapper.updateById(role);
        return toVO(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException(404, "角色不存在");
        }
        if (BUILT_IN_ROLES.contains(role.getCode())) {
            throw new BusinessException(400, "内置角色不允许删除");
        }
        Long userCount = userRoleMapper.selectCount(new LambdaQueryWrapper<SysUserRole>()
                .eq(SysUserRole::getRoleId, id));
        if (userCount != null && userCount > 0) {
            throw new BusinessException(400, "该角色已分配给用户，无法删除");
        }
        rolePermissionMapper.delete(new LambdaQueryWrapper<SysRolePermission>()
                .eq(SysRolePermission::getRoleId, id));
        roleMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignPermissions(Long id, List<Long> permissionIds) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException(404, "角色不存在");
        }
        // 超级管理员始终拥有全部权限，避免误操作导致系统无法管理
        if (SecurityUtils.ROLE_SUPER_ADMIN.equals(role.getCode())) {
            throw new BusinessException(400, "超级管理员的权限不允许修改");
        }
        Set<Long> distinctIds = new HashSet<>(permissionIds);
        if (!distinctIds.isEmpty()) {
            List<SysPermission> permissions = permissionMapper.selectBatchIds(distinctIds);
            if (permissions.size() != distinctIds.size()) {
                throw new BusinessException(400, "存在不合法的权限 ID");
            }
        }
        // 先删除旧关系再插入新关系，改动对持有该角色的用户立即生效
        rolePermissionMapper.delete(new LambdaQueryWrapper<SysRolePermission>()
                .eq(SysRolePermission::getRoleId, id));
        for (Long permissionId : distinctIds) {
            SysRolePermission relation = new SysRolePermission();
            relation.setRoleId(id);
            relation.setPermissionId(permissionId);
            rolePermissionMapper.insert(relation);
        }
    }

    @Override
    public List<PermissionVO> listPermissions() {
        return permissionMapper.selectList(new LambdaQueryWrapper<SysPermission>()
                        .orderByAsc(SysPermission::getId))
                .stream()
                .map(permission -> {
                    PermissionVO vo = new PermissionVO();
                    vo.setId(permission.getId());
                    vo.setCode(permission.getCode());
                    vo.setName(permission.getName());
                    vo.setType(permission.getType());
                    vo.setDescription(permission.getDescription());
                    return vo;
                })
                .collect(Collectors.toList());
    }

    /** 角色实体转 VO，并带出已分配权限 ID */
    private RoleVO toVO(SysRole role) {
        RoleVO vo = new RoleVO();
        vo.setId(role.getId());
        vo.setCode(role.getCode());
        vo.setName(role.getName());
        vo.setDescription(role.getDescription());
        vo.setCreatedAt(role.getCreatedAt());
        vo.setPermissionIds(permissionMapper.selectByRoleId(role.getId()).stream()
                .map(SysPermission::getId)
                .collect(Collectors.toList()));
        return vo;
    }
}
