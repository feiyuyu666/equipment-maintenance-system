package com.wzut.ems.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 新增/修改角色 DTO。
 */
@Data
@Schema(description = "角色保存请求")
public class RoleSaveRequest {

    @NotBlank(message = "角色编码不能为空")
    @Pattern(regexp = "^[A-Z][A-Z0-9_]{2,30}$", message = "角色编码需为大写字母、数字、下划线，长度 3-31 位")
    @Schema(description = "角色编码", example = "INSPECTOR")
    private String code;

    @NotBlank(message = "角色名称不能为空")
    @Size(max = 30, message = "角色名称长度不能超过 30 个字符")
    @Schema(description = "角色名称", example = "巡检员")
    private String name;

    @Size(max = 200, message = "角色描述长度不能超过 200 个字符")
    @Schema(description = "角色描述")
    private String description;
}
