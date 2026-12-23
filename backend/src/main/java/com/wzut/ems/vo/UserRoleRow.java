package com.wzut.ems.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户-角色关系行，用于批量查询用户角色时承载 JOIN 结果。
 */
@Data
@Schema(description = "用户角色关系")
public class UserRoleRow {

    private Long userId;

    private Long roleId;

    private String roleCode;

    private String roleName;
}
