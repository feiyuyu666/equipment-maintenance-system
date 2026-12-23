package com.wzut.ems.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 工单流转日志 VO：用于工单详情页展示流转轨迹。
 */
@Data
@Schema(description = "工单流转日志")
public class WorkOrderLogVO {

    @Schema(description = "日志 ID")
    private Long id;

    @Schema(description = "工单 ID")
    private Long workOrderId;

    @Schema(description = "变更前状态")
    private String fromStatus;

    @Schema(description = "变更后状态")
    private String toStatus;

    @Schema(description = "动作")
    private String action;

    @Schema(description = "操作人 ID")
    private Long operatorId;

    @Schema(description = "操作人昵称")
    private String operatorName;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "操作时间")
    private LocalDateTime createdAt;
}
