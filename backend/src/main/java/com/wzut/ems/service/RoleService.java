package com.wzut.ems.service;

import com.wzut.ems.dto.RoleSaveRequest;
import com.wzut.ems.vo.PermissionVO;
import com.wzut.ems.vo.RoleVO;

import java.util.List;

/**
 * 角色与权限管理业务接口。
 */
public interface RoleService {

    /** 查询全部角色（含已分配权限 ID） */
    List<RoleVO> list();

    /** 新增角色 */
    RoleVO create(RoleSaveRequest request);

    /** 修改角色 */
    RoleVO update(Long id, RoleSaveRequest request);

    /** 删除角色（内置角色与已分配用户的角色不可删除） */
    void delete(Long id);

    /** 给角色分配权限，修改后对持有该角色的用户立即生效 */
    void assignPermissions(Long id, List<Long> permissionIds);

    /** 查询系统全部权限 */
    List<PermissionVO> listPermissions();
}
