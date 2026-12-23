package com.wzut.ems.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

/**
 * JWT 令牌工具：负责签发、解析与校验令牌。
 * 令牌中包含 jti（唯一标识），退出登录时把 jti 写入黑名单即可让旧令牌失效。
 */
@Component
public class JwtTokenProvider {

    private final SecretKey secretKey;

    /** 令牌有效期（毫秒） */
    private final long expiration;

    public JwtTokenProvider(@Value("${jwt.secret}") String secret,
                            @Value("${jwt.expiration}") long expiration) {
        // HS256 要求密钥长度不少于 256 位（32 字节）
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiration = expiration;
    }

    /**
     * 签发访问令牌。
     *
     * @param userId   用户 ID，作为 subject
     * @param username 用户名
     */
    public String createToken(Long userId, String username) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expiration);
        return Jwts.builder()
                .id(UUID.randomUUID().toString())      // jti：用于退出登录黑名单
                .subject(String.valueOf(userId))
                .claim("username", username)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(secretKey)
                .compact();
    }

    /** 解析令牌（签名错误或过期会抛出 JwtException） */
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /** 判断令牌是否有效（签名正确且未过期） */
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /** 令牌有效期（秒），返回给前端 */
    public long getExpirationSeconds() {
        return expiration / 1000;
    }
}
