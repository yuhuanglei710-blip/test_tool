package com.testtool.common.security;

import com.testtool.common.config.AppProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 生成与解析。token 中仅放 userId，权限信息在过滤器中实时加载，避免角色变更后 token 失效问题。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtTokenService {

    private static final String CLAIM_USER_ID = "uid";

    private final AppProperties appProperties;
    private SecretKey secretKey;

    @PostConstruct
    public void init() {
        byte[] keyBytes = appProperties.getJwt().getSecret().getBytes(StandardCharsets.UTF_8);
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
    }

    public String createToken(Long userId) {
        Date now = new Date();
        Date expire = new Date(now.getTime() + appProperties.getJwt().getExpireMinutes() * 60_000);
        return Jwts.builder()
                .claim(CLAIM_USER_ID, userId)
                .issuedAt(now)
                .expiration(expire)
                .signWith(secretKey)
                .compact();
    }

    public Long parseUserId(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return claims.get(CLAIM_USER_ID, Long.class);
        } catch (Exception e) {
            log.debug("解析 JWT 失败: {}", e.getMessage());
            return null;
        }
    }
}
