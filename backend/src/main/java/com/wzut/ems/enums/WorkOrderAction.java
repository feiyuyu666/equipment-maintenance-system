package com.wzut.ems.enums;

import lombok.Getter;

/**
 * 工单可执行动作枚举：定义每个动作的起始状态、目标状态和所需权限。
 * 这样“状态流转规则”和“权限要求”集中在同一处，避免散落在 Controller 中。
 */
@Getter
public enum WorkOrderAction {

    /** 提交工单（报修人本人） */
    SUBMIT("提交工单", WorkOrderStatus.DRAFT, WorkOrderStatus.PENDING, "workorder:submit"),
    /** 审批通过（运维主管） */
    APPROVE("审批通过", WorkOrderStatus.PENDING, WorkOrderStatus.APPROVED, "workorder:approve"),
    /** 审批驳回（运维主管） */
    REJECT("审批驳回", WorkOrderStatus.PENDING, WorkOrderStatus.REJECTED, "workorder:approve"),
    /** 开始维修（被指派的工程师，若未指派则接单） */
    START("开始维修", WorkOrderStatus.APPROVED, WorkOrderStatus.IN_PROGRESS, "workorder:process"),
    /** 完成维修（维修工程师） */
    COMPLETE("完成维修", WorkOrderStatus.IN_PROGRESS, WorkOrderStatus.COMPLETED, "workorder:complete"),
    /** 验收关闭（运维主管） */
    CLOSE("验收关闭", WorkOrderStatus.COMPLETED, WorkOrderStatus.CLOSED, "workorder:close"),
    /** 重新提交（报修人，针对被驳回的工单） */
    RESUBMIT("重新提交", WorkOrderStatus.REJECTED, WorkOrderStatus.PENDING, "workorder:submit"),
    /** 撤销工单（报修人，仅草稿状态） */
    CANCEL("撤销工单", WorkOrderStatus.DRAFT, WorkOrderStatus.CANCELLED, "workorder:update");

    /** 动作中文名 */
    private final String label;
    /** 允许的起始状态 */
    private final WorkOrderStatus from;
    /** 流转后的目标状态 */
    private final WorkOrderStatus to;
    /** 执行该动作所需的权限编码 */
    private final String permission;

    WorkOrderAction(String label, WorkOrderStatus from, WorkOrderStatus to, String permission) {
        this.label = label;
        this.from = from;
        this.to = to;
        this.permission = permission;
    }
}
