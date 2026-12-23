package com.wzut.ems.security;

import com.wzut.ems.mapper.TokenBlacklistMapper;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT 认证过滤器：
 * 1）从 Authorization 头中取出 Bearer Token；
 * 2）校验签名与有效期；
 * 3）校验 jti 是否在黑名单（退出登录后旧 Token 必须失效）；
 * 4）从数据库加载最新的角色与权限，写入 SecurityContext。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String HEADER = "Authorization";
    private static final String PREFIX = "Bearer ";

    private final JwtTokenProvider jwtTokenProvider;
    private final UserDetailsServiceImpl userDetailsService;
    private final TokenBlacklistMapper tokenBlacklistMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = resolveToken(request);
        if (StringUtils.hasText(token) && jwtTokenProvider.validateToken(token)
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                Claims claims = jwtTokenProvider.parseToken(token);
                String jti = claims.getId();
                // 黑名单命中说明该令牌已退出登录，不再建立认证信息（后续由入口点返回 401）
                if (jti == null || tokenBlacklistMapper.countByJti(jti) > 0) {
                    filterChain.doFilter(request, response);
                    return;
                }
                Long userId = Long.valueOf(claims.getSubject());
                // 每次请求实时查询数据库权限，保证权限修改后立即生效
                LoginUser loginUser = userDetailsService.loadUserById(userId);
                if (loginUser.isEnabled()) {
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(loginUser, null, loginUser.getAuthorities());
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            } catch (UsernameNotFoundException | IllegalArgumentException e) {
                log.debug("JWT 解析失败或用户不存在: {}", e.getMessage());
            }
        }
        filterChain.doFilter(request, response);
    }

    /** 从请求头中提取令牌 */
    public static String resolveToken(HttpServletRequest request) {
        String header = request.getHeader(HEADER);
        if (StringUtils.hasText(header) && header.startsWith(PREFIX)) {
            return header.substring(PREFIX.length());
        }
        return null;
    }
}
