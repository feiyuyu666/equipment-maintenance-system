package com.wzut.ems.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户信息 VO：只返回前端需要的字段，绝不包含密码。
 */
@Data
@Schema(description = "用户信息")
public class UserVO {

    @Schema(description = "用户 ID")
    private Long id;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "状态：1 启用，0 禁用")
    private Integer status;

    @Schema(description = "用户拥有的角色")
    private List<RoleSimpleVO> roles;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}
