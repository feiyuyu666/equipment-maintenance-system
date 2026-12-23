package com.wzut.ems.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * 用户列表查询参数（服务端分页 + 关键字/状态/角色筛选）。
 */
@Data
@Schema(description = "用户查询参数")
public class UserQuery {

    @Min(value = 1, message = "页码最小为 1")
    @Schema(description = "页码", example = "1")
    private Long page = 1L;

    @Min(value = 1, message = "每页条数最小为 1")
    @Max(value = 100, message = "每页条数最大为 100")
    @Schema(description = "每页条数", example = "10")
    private Long size = 10L;

    @Schema(description = "关键字：用户名或昵称")
    private String keyword;

    @Schema(description = "状态：1 启用，0 禁用")
    private Integer status;

    @Schema(description = "角色编码，如 TECHNICIAN")
    private String roleCode;
}
