package com.wzut.ems.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 给用户分配角色 DTO（支持一次分配多个角色）。
 */
@Data
@Schema(description = "用户角色分配请求")
public class RoleAssignRequest {

    @NotEmpty(message = "至少需要选择一个角色")
    @Schema(description = "角色 ID 列表")
    private List<Long> roleIds;
}
