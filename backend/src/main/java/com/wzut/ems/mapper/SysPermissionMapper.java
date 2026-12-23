package com.wzut.ems.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wzut.ems.entity.SysPermission;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 权限数据访问层：查询用户权限编码、角色的权限列表。
 */
public interface SysPermissionMapper extends BaseMapper<SysPermission> {

    /** 查询用户拥有的全部权限编码（用户 -> 角色 -> 权限 三表关联） */
    @Select("SELECT DISTINCT p.code FROM sys_permission p "
            + "INNER JOIN sys_role_permission rp ON rp.permission_id = p.id "
            + "INNER JOIN sys_user_role ur ON ur.role_id = rp.role_id "
            + "WHERE ur.user_id = #{userId} ORDER BY p.code")
    List<String> selectCodesByUserId(@Param("userId") Long userId);

    /** 查询某个角色已分配的权限 */
    @Select("SELECT p.* FROM sys_permission p "
            + "INNER JOIN sys_role_permission rp ON rp.permission_id = p.id "
            + "WHERE rp.role_id = #{roleId} ORDER BY p.id")
    List<SysPermission> selectByRoleId(@Param("roleId") Long roleId);
}
