package com.wzut.ems.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 管理员新增用户 DTO。
 */
@Data
@Schema(description = "新增用户请求")
public class UserCreateRequest {

    @NotBlank(message = "用户名不能为空")
    @Pattern(regexp = "^[A-Za-z0-9_]{3,20}$", message = "用户名只能包含字母、数字、下划线，长度 3-20 位")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d!@#$%^&*._-]{6,32}$",
            message = "密码长度需为 6-32 位，且必须同时包含字母和数字")
    private String password;

    @Size(max = 20, message = "昵称长度不能超过 20 个字符")
    private String nickname;

    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱长度不能超过 100 个字符")
    private String email;

    @Schema(description = "状态：1 启用，0 禁用", example = "1")
    private Integer status;

    @Schema(description = "角色 ID 列表")
    private List<Long> roleIds;
}
