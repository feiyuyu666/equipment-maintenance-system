package com.wzut.ems.controller;

import com.wzut.ems.common.PageResult;
import com.wzut.ems.common.Result;
import com.wzut.ems.dto.WorkOrderActionRequest;
import com.wzut.ems.dto.WorkOrderAssignRequest;
import com.wzut.ems.dto.WorkOrderCompleteRequest;
import com.wzut.ems.dto.WorkOrderCreateRequest;
import com.wzut.ems.dto.WorkOrderQuery;
import com.wzut.ems.dto.WorkOrderRejectRequest;
import com.wzut.ems.dto.WorkOrderUpdateRequest;
import com.wzut.ems.service.WorkOrderService;
import com.wzut.ems.vo.WorkOrderLogVO;
import com.wzut.ems.vo.WorkOrderVO;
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

import java.util.List;

/**
 * 维修工单接口：CRUD + 跨角色状态流转。
 * 每个动作都有独立的权限编码，后端强制校验；无权限返回 403。
 */
@Tag(name = "06-工单管理", description = "工单增删改查与状态流转（提交/审批/指派/维修/完成/关闭）")
@RestController
@RequestMapping("/api/work-orders")
@RequiredArgsConstructor
public class WorkOrderController {

    private final WorkOrderService workOrderService;

    @Operation(summary = "工单分页列表", description = "支持关键字、状态、优先级、设备、报修人、维修人筛选")
    @GetMapping
    @PreAuthorize("hasAuthority('workorder:list')")
    public Result<PageResult<WorkOrderVO>> page(@Valid @ParameterObject WorkOrderQuery query) {
        return Result.success(workOrderService.page(query));
    }

    @Operation(summary = "工单详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('workorder:list')")
    public Result<WorkOrderVO> getById(@PathVariable Long id) {
        return Result.success(workOrderService.getById(id));
    }

    @Operation(summary = "工单流转日志")
    @GetMapping("/{id}/logs")
    @PreAuthorize("hasAuthority('workorder:list')")
    public Result<List<WorkOrderLogVO>> logs(@PathVariable Long id) {
        return Result.success(workOrderService.listLogs(id));
    }

    @Operation(summary = "创建工单", description = "创建后状态为草稿 DRAFT")
    @PostMapping
    @PreAuthorize("hasAuthority('workorder:create')")
    public Result<WorkOrderVO> create(@Valid @RequestBody WorkOrderCreateRequest request) {
        return Result.success("创建工单成功", workOrderService.create(request));
    }

    @Operation(summary = "修改工单", description = "仅报修人本人可修改草稿/已驳回的工单")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('workorder:update')")
    public Result<WorkOrderVO> update(@PathVariable Long id,
                                      @Valid @RequestBody WorkOrderUpdateRequest request) {
        return Result.success("修改工单成功", workOrderService.update(id, request));
    }

    @Operation(summary = "删除工单", description = "仅报修人本人可删除草稿/已驳回的工单")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('workorder:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        workOrderService.delete(id);
        return Result.success("删除工单成功", null);
    }

    @Operation(summary = "提交工单", description = "DRAFT -> PENDING，仅报修人本人")
    @PostMapping("/{id}/submit")
    @PreAuthorize("hasAuthority('workorder:submit')")
    public Result<WorkOrderVO> submit(@PathVariable Long id,
                                      @RequestBody(required = false) WorkOrderActionRequest request) {
        return Result.success("提交成功", workOrderService.submit(id, remarkOf(request)));
    }

    @Operation(summary = "重新提交工单", description = "REJECTED -> PENDING，仅报修人本人")
    @PostMapping("/{id}/resubmit")
    @PreAuthorize("hasAuthority('workorder:submit')")
    public Result<WorkOrderVO> resubmit(@PathVariable Long id,
                                        @RequestBody(required = false) WorkOrderActionRequest request) {
        return Result.success("重新提交成功", workOrderService.resubmit(id, remarkOf(request)));
    }

    @Operation(summary = "审批通过", description = "PENDING -> APPROVED，需要 workorder:approve 权限")
    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('workorder:approve')")
    public Result<WorkOrderVO> approve(@PathVariable Long id,
                                       @RequestBody(required = false) WorkOrderActionRequest request) {
        return Result.success("审批通过", workOrderService.approve(id, remarkOf(request)));
    }

    @Operation(summary = "审批驳回", description = "PENDING -> REJECTED，必须填写驳回原因")
    @PostMapping("/{id}/reject")
    @PreAuthorize("hasAuthority('workorder:approve')")
    public Result<WorkOrderVO> reject(@PathVariable Long id,
                                      @Valid @RequestBody WorkOrderRejectRequest request) {
        return Result.success("已驳回", workOrderService.reject(id, request.getRemark()));
    }

    @Operation(summary = "指派维修工程师", description = "需要 workorder:assign 权限，目标用户必须拥有 TECHNICIAN 角色")
    @PostMapping("/{id}/assign")
    @PreAuthorize("hasAuthority('workorder:assign')")
    public Result<WorkOrderVO> assign(@PathVariable Long id,
                                      @Valid @RequestBody WorkOrderAssignRequest request) {
        return Result.success("指派成功",
                workOrderService.assign(id, request.getTechnicianId(), request.getRemark()));
    }

    @Operation(summary = "开始维修/接单", description = "APPROVED -> IN_PROGRESS，只能操作指派给自己的工单")
    @PostMapping("/{id}/start")
    @PreAuthorize("hasAuthority('workorder:process')")
    public Result<WorkOrderVO> start(@PathVariable Long id,
                                     @RequestBody(required = false) WorkOrderActionRequest request) {
        return Result.success("已开始维修", workOrderService.start(id, remarkOf(request)));
    }

    @Operation(summary = "完成维修", description = "IN_PROGRESS -> COMPLETED，必须填写维修结果")
    @PostMapping("/{id}/complete")
    @PreAuthorize("hasAuthority('workorder:complete')")
    public Result<WorkOrderVO> complete(@PathVariable Long id,
                                        @Valid @RequestBody WorkOrderCompleteRequest request) {
        return Result.success("维修完成", workOrderService.complete(id, request.getResult()));
    }

    @Operation(summary = "验收关闭", description = "COMPLETED -> CLOSED，需要 workorder:close 权限")
    @PostMapping("/{id}/close")
    @PreAuthorize("hasAuthority('workorder:close')")
    public Result<WorkOrderVO> close(@PathVariable Long id,
                                     @RequestBody(required = false) WorkOrderActionRequest request) {
        return Result.success("工单已关闭", workOrderService.close(id, remarkOf(request)));
    }

    /** 兼容不传请求体的情况 */
    private String remarkOf(WorkOrderActionRequest request) {
        return request == null ? null : request.getRemark();
    }
}
