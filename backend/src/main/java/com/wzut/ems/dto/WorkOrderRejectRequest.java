package com.wzut.ems.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 审批驳回 DTO：驳回必须填写原因，便于报修人修改。
 */
@Data
@Schema(description = "驳回工单请求")
public class WorkOrderRejectRequest {

    @NotBlank(message = "驳回原因不能为空")
    @Size(max = 200, message = "驳回原因长度不能超过 200 个字符")
    @Schema(description = "驳回原因", example = "故障描述不清晰，请补充现场照片")
    private String remark;
}
