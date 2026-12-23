package com.wzut.ems.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 权限实体（对应表 sys_permission），权限粒度到接口/操作级，
 * 例如 device:create、workorder:approve。
 */
@Data
@TableName("sys_permission")
public class SysPermission {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 权限编码，唯一，与 @PreAuthorize("hasAuthority('...')") 对应 */
    private String code;

    /** 权限名称 */
    private String name;

    /** 权限类型：MENU 菜单 / API 接口操作 */
    private String type;

    /** 权限说明 */
    private String description;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
