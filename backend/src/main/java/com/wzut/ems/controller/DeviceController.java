package com.wzut.ems.controller;

import com.wzut.ems.common.PageResult;
import com.wzut.ems.common.Result;
import com.wzut.ems.dto.DeviceQuery;
import com.wzut.ems.dto.DeviceSaveRequest;
import com.wzut.ems.service.DeviceService;
import com.wzut.ems.vo.DeviceVO;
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
 * 设备台账接口：完整 CRUD + 服务端分页/搜索。
 */
@Tag(name = "05-设备管理", description = "设备台账增删改查")
@RestController
@RequestMapping("/api/devices")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;

    @Operation(summary = "设备分页列表", description = "支持关键字（编号/名称）与状态筛选")
    @GetMapping
    @PreAuthorize("hasAuthority('device:list')")
    public Result<PageResult<DeviceVO>> page(@Valid @ParameterObject DeviceQuery query) {
        return Result.success(deviceService.page(query));
    }

    @Operation(summary = "设备详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('device:list')")
    public Result<DeviceVO> getById(@PathVariable Long id) {
        return Result.success(deviceService.getById(id));
    }

    @Operation(summary = "新增设备")
    @PostMapping
    @PreAuthorize("hasAuthority('device:create')")
    public Result<DeviceVO> create(@Valid @RequestBody DeviceSaveRequest request) {
        return Result.success("新增设备成功", deviceService.create(request));
    }

    @Operation(summary = "修改设备")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('device:update')")
    public Result<DeviceVO> update(@PathVariable Long id, @Valid @RequestBody DeviceSaveRequest request) {
        return Result.success("修改设备成功", deviceService.update(id, request));
    }

    @Operation(summary = "删除设备", description = "设备下存在工单时不允许删除")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('device:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        deviceService.delete(id);
        return Result.success("删除设备成功", null);
    }
}
