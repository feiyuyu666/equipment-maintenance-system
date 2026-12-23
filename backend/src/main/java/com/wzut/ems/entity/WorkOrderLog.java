package com.wzut.ems.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 工单流转日志（对应表 work_order_log）：记录每一次状态变更的操作人与备注，便于追溯。
 */
@Data
@TableName("work_order_log")
public class WorkOrderLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long workOrderId;

    /** 变更前状态 */
    private String fromStatus;

    /** 变更后状态 */
    private String toStatus;

    /** 操作动作：SUBMIT/APPROVE/REJECT/ASSIGN/START/COMPLETE/CLOSE/RESUBMIT/CANCEL */
    private String action;

    /** 操作人用户 ID */
    private Long operatorId;

    /** 操作备注 */
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
