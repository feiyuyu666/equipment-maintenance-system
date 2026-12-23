package com.wzut.ems.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 完成维修 DTO：必须填写维修结果。
 */
@Data
@Schema(description = "完成维修请求")
public class WorkOrderCompleteRequest {

    @NotBlank(message = "维修结果不能为空")
    @Size(max = 500, message = "维修结果长度不能超过 500 个字符")
    @Schema(description = "维修结果说明", example = "更换主轴轴承并完成试运行")
    private String result;
}
