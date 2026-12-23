package com.wzut.ems.service;

import com.wzut.ems.common.PageResult;
import com.wzut.ems.dto.UserCreateRequest;
import com.wzut.ems.dto.UserQuery;
import com.wzut.ems.dto.UserUpdateRequest;
import com.wzut.ems.vo.UserVO;

import java.util.List;

/**
 * 用户管理业务接口（仅管理员使用）。
 */
public interface UserService {

    /** 分页查询用户 */
    PageResult<UserVO> page(UserQuery query);

    /** 查询用户详情（含角色） */
    UserVO getById(Long id);

    /** 新增用户 */
    UserVO create(UserCreateRequest request);

    /** 修改用户基本信息/启用禁用 */
    UserVO update(Long id, UserUpdateRequest request);

    /** 删除用户 */
    void delete(Long id);

    /** 给用户分配角色（支持多个角色） */
    void assignRoles(Long id, List<Long> roleIds);
}
