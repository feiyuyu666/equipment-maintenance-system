package com.wzut.ems.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 工单流转动作请求：提交/审批/驳回/开始维修/验收关闭共用，备注可选。
 */
@Data
@Schema(description = "工单流转动作请求")
public class WorkOrderActionRequest {

    @Size(max = 200, message = "备注长度不能超过 200 个字符")
    @Schema(description = "操作备注", example = "审批通过，请尽快处理")
    private String remark;
}
