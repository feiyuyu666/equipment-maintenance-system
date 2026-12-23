package com.wzut.ems.controller;

import com.wzut.ems.common.PageResult;
import com.wzut.ems.common.Result;
import com.wzut.ems.dto.RoleAssignRequest;
import com.wzut.ems.dto.UserCreateRequest;
import com.wzut.ems.dto.UserQuery;
import com.wzut.ems.dto.UserUpdateRequest;
import com.wzut.ems.service.UserService;
import com.wzut.ems.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户管理接口：每个接口都用 @PreAuthorize 在后端强制校验权限。
 */
@Tag(name = "02-用户管理", description = "用户增删改查、启用禁用、分配角色")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "用户分页列表", description = "支持关键字、状态、角色编码筛选")
    @GetMapping
    @PreAuthorize("hasAuthority('user:list')")
    public Result<PageResult<UserVO>> page(@Valid @ParameterObject UserQuery query) {
        return Result.success(userService.page(query));
    }

    @Operation(summary = "用户详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('user:list')")
    public Result<UserVO> getById(@PathVariable Long id) {
        return Result.success(userService.getById(id));
    }

    @Operation(summary = "新增用户")
    @PostMapping
    @PreAuthorize("hasAuthority('user:create')")
    public Result<UserVO> create(@Valid @RequestBody UserCreateRequest request) {
        return Result.success("新增用户成功", userService.create(request));
    }

    @Operation(summary = "修改用户", description = "可修改昵称、邮箱与启用状态")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('user:update')")
    public Result<UserVO> update(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest request) {
        return Result.success("修改用户成功", userService.update(id, request));
    }

    @Operation(summary = "删除用户")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('user:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return Result.success("删除用户成功", null);
    }

    @Operation(summary = "分配角色", description = "一个用户可以分配多个角色")
    @PutMapping("/{id}/roles")
    @PreAuthorize("hasAuthority('user:assign-role')")
    public Result<Void> assignRoles(@PathVariable Long id, @Valid @RequestBody RoleAssignRequest request) {
        userService.assignRoles(id, request.getRoleIds());
        return Result.success("分配角色成功", null);
    }
}
