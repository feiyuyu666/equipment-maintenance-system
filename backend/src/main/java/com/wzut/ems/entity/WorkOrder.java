package com.wzut.ems.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 维修工单实体（对应表 work_order）。
 * 一个设备可以有多张工单（一对多），工单按状态机流转。
 */
@Data
@TableName("work_order")
public class WorkOrder {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 工单号，唯一 */
    private String orderNo;

    /** 关联设备 ID（外键 -> device.id） */
    private Long deviceId;

    /** 工单标题 */
    private String title;

    /** 故障描述 */
    private String description;

    /** 优先级：LOW / MEDIUM / HIGH */
    private String priority;

    /** 状态：DRAFT/PENDING/APPROVED/REJECTED/IN_PROGRESS/COMPLETED/CLOSED/CANCELLED */
    private String status;

    /** 报修人用户 ID */
    private Long createdBy;

    /** 指派维修工程师用户 ID（可空） */
    private Long assignedTo;

    /** 维修结果说明 */
    private String result;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
