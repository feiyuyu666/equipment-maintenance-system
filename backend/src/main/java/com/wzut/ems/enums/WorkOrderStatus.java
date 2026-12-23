package com.wzut.ems.enums;

import lombok.Getter;

/**
 * 工单状态枚举：工单只能按状态机规则流转，非法跳转由业务层拒绝。
 */
@Getter
public enum WorkOrderStatus {

    /** 草稿：报修人创建后尚未提交，可编辑/删除 */
    DRAFT("草稿"),
    /** 待审批：已提交，等待运维主管审批 */
    PENDING("待审批"),
    /** 待维修：审批通过，等待指派/接单 */
    APPROVED("待维修"),
    /** 已驳回：审批不通过，报修人可修改后重新提交 */
    REJECTED("已驳回"),
    /** 维修中：工程师已接单，正在处理 */
    IN_PROGRESS("维修中"),
    /** 已完成：工程师填写维修结果 */
    COMPLETED("已完成"),
    /** 已关闭：主管验收关闭 */
    CLOSED("已关闭"),
    /** 已撤销：报修人撤销草稿 */
    CANCELLED("已撤销");

    /** 状态中文名称 */
    private final String label;

    WorkOrderStatus(String label) {
        this.label = label;
    }

    /** 根据数据库中的字符串状态转换为枚举，非法值抛出异常 */
    public static WorkOrderStatus of(String value) {
        for (WorkOrderStatus status : values()) {
            if (status.name().equals(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("非法的工单状态: " + value);
    }
}
