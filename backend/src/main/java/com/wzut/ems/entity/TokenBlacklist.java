package com.wzut.ems.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * JWT 黑名单实体（对应表 sys_token_blacklist）。
 * 用户退出登录时把当前令牌的 jti 写入该表，之后使用旧 Token 调用接口将返回 401。
 */
@Data
@TableName("sys_token_blacklist")
public class TokenBlacklist {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** JWT 唯一标识 */
    private String jti;

    /** 令牌所属用户 */
    private Long userId;

    /** 令牌原始过期时间，过期后可清理，避免表无限增长 */
    private LocalDateTime expireAt;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
