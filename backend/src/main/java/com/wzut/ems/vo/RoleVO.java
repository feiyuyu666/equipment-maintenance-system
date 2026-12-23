package com.wzut.ems.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 角色 VO：包含角色已分配的权限 ID，供角色管理页面回显权限树。
 */
@Data
@Schema(description = "角色信息")
public class RoleVO {

    @Schema(description = "角色 ID")
    private Long id;

    @Schema(description = "角色编码")
    private String code;

    @Schema(description = "角色名称")
    private String name;

    @Schema(description = "角色描述")
    private String description;

    @Schema(description = "已分配的权限 ID 列表")
    private List<Long> permissionIds;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}
