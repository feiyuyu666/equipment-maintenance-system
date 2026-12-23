package com.wzut.ems.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理员修改用户 DTO（不包含密码，密码修改走独立接口）。
 */
@Data
@Schema(description = "修改用户请求")
public class UserUpdateRequest {

    @Size(max = 20, message = "昵称长度不能超过 20 个字符")
    private String nickname;

    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱长度不能超过 100 个字符")
    private String email;

    @Min(value = 0, message = "状态只能为 0 或 1")
    @Max(value = 1, message = "状态只能为 0 或 1")
    @Schema(description = "状态：1 启用，0 禁用")
    private Integer status;
}
