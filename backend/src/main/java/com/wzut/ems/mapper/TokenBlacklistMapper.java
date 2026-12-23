package com.wzut.ems.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wzut.ems.entity.TokenBlacklist;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;

/**
 * JWT 黑名单数据访问层。
 */
public interface TokenBlacklistMapper extends BaseMapper<TokenBlacklist> {

    /** 判断某个 jti 是否已被加入黑名单（退出登录后） */
    @Select("SELECT COUNT(1) FROM sys_token_blacklist WHERE jti = #{jti}")
    int countByJti(@Param("jti") String jti);

    /** 清理已经自然过期的黑名单记录，避免表无限增长 */
    @Delete("DELETE FROM sys_token_blacklist WHERE expire_at < #{now}")
    int deleteExpired(@Param("now") LocalDateTime now);
}
