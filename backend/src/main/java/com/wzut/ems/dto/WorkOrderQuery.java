package com.wzut.ems.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * 工单列表查询参数（服务端分页 + 多条件筛选）。
 */
@Data
@Schema(description = "工单查询参数")
public class WorkOrderQuery {

    @Min(value = 1, message = "页码最小为 1")
    @Schema(description = "页码", example = "1")
    private Long page = 1L;

    @Min(value = 1, message = "每页条数最小为 1")
    @Max(value = 100, message = "每页条数最大为 100")
    @Schema(description = "每页条数", example = "10")
    private Long size = 10L;

    @Schema(description = "关键字：工单号、标题或设备名称")
    private String keyword;

    @Schema(description = "工单状态")
    private String status;

    @Schema(description = "优先级")
    private String priority;

    @Schema(description = "设备 ID")
    private Long deviceId;

    @Schema(description = "报修人 ID")
    private Long createdBy;

    @Schema(description = "维修工程师 ID")
    private Long assignedTo;
}
