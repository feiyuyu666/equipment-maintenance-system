package com.wzut.ems.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wzut.ems.entity.SysRole;
import com.wzut.ems.vo.UserRoleRow;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Collection;
import java.util.List;

/**
 * 角色数据访问层：包含按用户查询角色、批量查询用户角色关系等关联查询。
 */
public interface SysRoleMapper extends BaseMapper<SysRole> {

    /** 查询某个用户拥有的角色列表 */
    @Select("SELECT r.* FROM sys_role r INNER JOIN sys_user_role ur ON ur.role_id = r.id "
            + "WHERE ur.user_id = #{userId} ORDER BY r.id")
    List<SysRole> selectByUserId(@Param("userId") Long userId);

    /** 查询某个用户的角色编码列表，用于构建 ROLE_xxx 权限 */
    @Select("SELECT r.code FROM sys_role r INNER JOIN sys_user_role ur ON ur.role_id = r.id "
            + "WHERE ur.user_id = #{userId}")
    List<String> selectRoleCodesByUserId(@Param("userId") Long userId);

    /** 批量查询多个用户的角色关系，避免用户列表出现 N+1 查询 */
    List<UserRoleRow> selectUserRoleRows(@Param("userIds") Collection<Long> userIds);
}
