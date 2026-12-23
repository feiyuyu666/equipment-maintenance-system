package com.wzut.ems.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建工单 DTO。
 */
@Data
@Schema(description = "创建工单请求")
public class WorkOrderCreateRequest {

    @NotNull(message = "必须选择设备")
    @Schema(description = "设备 ID", example = "1")
    private Long deviceId;

    @NotBlank(message = "工单标题不能为空")
    @Size(max = 60, message = "工单标题长度不能超过 60 个字符")
    @Schema(description = "工单标题", example = "主轴异响，需要检修")
    private String title;

    @Size(max = 500, message = "故障描述长度不能超过 500 个字符")
    @Schema(description = "故障描述")
    private String description;

    @NotBlank(message = "优先级不能为空")
    @Pattern(regexp = "^(LOW|MEDIUM|HIGH)$", message = "优先级只能为 LOW、MEDIUM、HIGH")
    @Schema(description = "优先级", example = "HIGH")
    private String priority;
}
