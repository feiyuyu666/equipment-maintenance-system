package com.wzut.ems.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 给角色分配权限 DTO：权限 ID 列表可为空（表示收回该角色的全部权限）。
 */
@Data
@Schema(description = "角色权限分配请求")
public class PermissionAssignRequest {

    @NotNull(message = "权限 ID 列表不能为空")
    @Schema(description = "权限 ID 列表，传空数组表示清空权限")
    private List<Long> permissionIds;
}
