package com.wzut.ems.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 权限 VO：供前端渲染权限列表与权限分配界面。
 */
@Data
@Schema(description = "权限信息")
public class PermissionVO {

    @Schema(description = "权限 ID")
    private Long id;

    @Schema(description = "权限编码，如 workorder:approve")
    private String code;

    @Schema(description = "权限名称")
    private String name;

    @Schema(description = "权限类型：MENU / API")
    private String type;

    @Schema(description = "权限说明")
    private String description;
}
