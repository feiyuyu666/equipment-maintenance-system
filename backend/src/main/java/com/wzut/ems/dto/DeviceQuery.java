package com.wzut.ems.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * 设备列表查询参数（服务端分页 + 关键字/状态筛选）。
 */
@Data
@Schema(description = "设备查询参数")
public class DeviceQuery {

    @Min(value = 1, message = "页码最小为 1")
    @Schema(description = "页码", example = "1")
    private Long page = 1L;

    @Min(value = 1, message = "每页条数最小为 1")
    @Max(value = 100, message = "每页条数最大为 100")
    @Schema(description = "每页条数", example = "10")
    private Long size = 10L;

    @Schema(description = "关键字：设备编号或名称")
    private String keyword;

    @Schema(description = "设备状态")
    private String status;
}
