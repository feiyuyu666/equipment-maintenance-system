package com.wzut.ems.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 登录结果 VO：包含 JWT 令牌、有效期以及当前用户的角色/权限。
 */
@Data
@Schema(description = "登录结果")
public class LoginVO {

    @Schema(description = "JWT 令牌，后续请求放在 Authorization: Bearer <token> 中")
    private String token;

    @Schema(description = "令牌类型", example = "Bearer")
    private String tokenType;

    @Schema(description = "有效期（秒）")
    private Long expiresIn;

    @Schema(description = "当前登录用户信息")
    private CurrentUserVO user;
}
