package com.wzut.ems.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 新增/修改设备 DTO。
 */
@Data
@Schema(description = "设备保存请求")
public class DeviceSaveRequest {

    @NotBlank(message = "设备编号不能为空")
    @Pattern(regexp = "^[A-Za-z0-9-]{3,30}$", message = "设备编号只能包含字母、数字、短横线，长度 3-30 位")
    @Schema(description = "设备编号", example = "DEV-CNC-001")
    private String deviceCode;

    @NotBlank(message = "设备名称不能为空")
    @Size(max = 50, message = "设备名称长度不能超过 50 个字符")
    @Schema(description = "设备名称", example = "数控机床 A")
    private String deviceName;

    @Size(max = 30, message = "设备类型长度不能超过 30 个字符")
    @Schema(description = "设备类型", example = "数控机床")
    private String deviceType;

    @Size(max = 100, message = "安装位置长度不能超过 100 个字符")
    @Schema(description = "安装位置", example = "一号车间 A 区")
    private String location;

    @NotBlank(message = "设备状态不能为空")
    @Pattern(regexp = "^(RUNNING|STOPPED|FAULT|MAINTENANCE)$",
            message = "设备状态只能为 RUNNING、STOPPED、FAULT、MAINTENANCE")
    @Schema(description = "设备状态", example = "RUNNING")
    private String status;

    @Size(max = 200, message = "备注长度不能超过 200 个字符")
    @Schema(description = "备注")
    private String remark;
}
