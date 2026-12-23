package com.wzut.ems.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wzut.ems.entity.SysUser;
import com.wzut.ems.vo.UserVO;
import org.apache.ibatis.annotations.Param;

/**
 * 用户数据访问层：继承 MyBatis-Plus 的 BaseMapper 获得单表 CRUD，
 * 复杂分页查询写在 resources/mapper/SysUserMapper.xml 中。
 */
public interface SysUserMapper extends BaseMapper<SysUser> {

    /**
     * 用户分页查询（支持关键字、状态、角色编码筛选）。
     * SQL 见 resources/mapper/SysUserMapper.xml。
     */
    IPage<UserVO> selectUserPage(Page<UserVO> page,
                                 @Param("keyword") String keyword,
                                 @Param("status") Integer status,
                                 @Param("roleCode") String roleCode);
}
