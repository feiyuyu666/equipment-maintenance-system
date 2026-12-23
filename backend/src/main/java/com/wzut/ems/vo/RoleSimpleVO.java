package com.wzut.ems.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 角色简要信息 VO：用于用户列表展示，避免把角色实体直接暴露。
 */
@Data
@Schema(description = "角色简要信息")
public class RoleSimpleVO {

    @Schema(description = "角色 ID")
    private Long id;

    @Schema(description = "角色编码")
    private String code;

    @Schema(description = "角色名称")
    private String name;
}
