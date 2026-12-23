package com.wzut.ems.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 当前登录用户 VO：登录成功或调用 /api/auth/me 时返回角色与权限编码，
 * 前端据此决定显示哪些菜单（仅用于展示，真正校验在后端）。
 */
@Data
@Schema(description = "当前登录用户信息")
public class CurrentUserVO {

    @Schema(description = "用户 ID")
    private Long id;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "角色编码列表")
    private java.util.List<String> roles;

    @Schema(description = "权限编码列表")
    private java.util.List<String> permissions;
}
