package com.wzut.ems.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 工单 VO：列表与详情共用，包含设备名称、报修人、维修人等关联信息。
 */
@Data
@Schema(description = "维修工单信息")
public class WorkOrderVO {

    @Schema(description = "工单 ID")
    private Long id;

    @Schema(description = "工单号")
    private String orderNo;

    @Schema(description = "设备 ID")
    private Long deviceId;

    @Schema(description = "设备编号")
    private String deviceCode;

    @Schema(description = "设备名称")
    private String deviceName;

    @Schema(description = "工单标题")
    private String title;

    @Schema(description = "故障描述")
    private String description;

    @Schema(description = "优先级：LOW/MEDIUM/HIGH")
    private String priority;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "报修人 ID")
    private Long createdBy;

    @Schema(description = "报修人昵称")
    private String createdByName;

    @Schema(description = "维修工程师 ID")
    private Long assignedTo;

    @Schema(description = "维修工程师昵称")
    private String assignedToName;

    @Schema(description = "维修结果")
    private String result;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
