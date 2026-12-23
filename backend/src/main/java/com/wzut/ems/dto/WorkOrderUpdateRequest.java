package com.wzut.ems.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 修改工单 DTO：仅允许报修人在草稿/被驳回状态下修改。
 */
@Data
@Schema(description = "修改工单请求")
public class WorkOrderUpdateRequest {

    @Schema(description = "设备 ID")
    private Long deviceId;

    @Size(max = 60, message = "工单标题长度不能超过 60 个字符")
    private String title;

    @Size(max = 500, message = "故障描述长度不能超过 500 个字符")
    private String description;

    @Pattern(regexp = "^(LOW|MEDIUM|HIGH)$", message = "优先级只能为 LOW、MEDIUM、HIGH")
    private String priority;
}
