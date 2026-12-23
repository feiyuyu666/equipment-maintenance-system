package com.wzut.ems.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 指派维修工程师 DTO。
 */
@Data
@Schema(description = "指派工单请求")
public class WorkOrderAssignRequest {

    @NotNull(message = "必须选择维修工程师")
    @Schema(description = "维修工程师用户 ID", example = "3")
    private Long technicianId;

    @Size(max = 200, message = "备注长度不能超过 200 个字符")
    @Schema(description = "指派说明")
    private String remark;
}
