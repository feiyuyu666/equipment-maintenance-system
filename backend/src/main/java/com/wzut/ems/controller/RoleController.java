package com.wzut.ems.controller;

import com.wzut.ems.common.Result;
import com.wzut.ems.dto.PermissionAssignRequest;
import com.wzut.ems.dto.RoleSaveRequest;
import com.wzut.ems.service.RoleService;
import com.wzut.ems.vo.PermissionVO;
import com.wzut.ems.vo.RoleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 角色管理接口：角色增删改查与权限分配。
 */
@Tag(name = "03-角色管理", description = "角色增删改查、角色权限分配")
@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @Operation(summary = "角色列表", description = "返回全部角色及其已分配的权限 ID")
    @GetMapping
    @PreAuthorize("hasAuthority('role:list')")
    public Result<List<RoleVO>> list() {
        return Result.success(roleService.list());
    }

    @Operation(summary = "新增角色")
    @PostMapping
    @PreAuthorize("hasAuthority('role:create')")
    public Result<RoleVO> create(@Valid @RequestBody RoleSaveRequest request) {
        return Result.success("新增角色成功", roleService.create(request));
    }

    @Operation(summary = "修改角色")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('role:update')")
    public Result<RoleVO> update(@PathVariable Long id, @Valid @RequestBody RoleSaveRequest request) {
        return Result.success("修改角色成功", roleService.update(id, request));
    }

    @Operation(summary = "删除角色", description = "内置角色与已分配用户的角色不可删除")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('role:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        roleService.delete(id);
        return Result.success("删除角色成功", null);
    }

    @Operation(summary = "分配权限", description = "修改后，持有该角色的用户下一次请求立即按新权限生效")
    @PutMapping("/{id}/permissions")
    @PreAuthorize("hasAuthority('role:assign-permission')")
    public Result<Void> assignPermissions(@PathVariable Long id,
                                         @Valid @RequestBody PermissionAssignRequest request) {
        roleService.assignPermissions(id, request.getPermissionIds());
        return Result.success("分配权限成功", null);
    }
}
