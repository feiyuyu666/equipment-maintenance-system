package com.wzut.ems.controller;

import com.wzut.ems.common.Result;
import com.wzut.ems.service.RoleService;
import com.wzut.ems.vo.PermissionVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 权限查询接口：供角色管理页面展示完整权限清单。
 */
@Tag(name = "04-权限管理", description = "查询系统全部权限")
@RestController
@RequestMapping("/api/permissions")
@RequiredArgsConstructor
public class PermissionController {

    private final RoleService roleService;

    @Operation(summary = "权限列表", description = "返回系统内所有接口级权限")
    @GetMapping
    @PreAuthorize("hasAuthority('permission:list')")
    public Result<List<PermissionVO>> list() {
        return Result.success(roleService.listPermissions());
    }
}
