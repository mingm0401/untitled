package com.itheima.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

/**
 * JWT 工具类：生成和解析 token
 */
public class JwtUtil {

    private static final String SECRET = "shetuan-jwt-secret-key-2026-have-fun";
    private static final long EXPIRE = 7 * 24 * 60 * 60 * 1000L; // 7 天
    private static final SecretKey KEY = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));

    /** 生成 token */
    public static String createToken(Long userId, String username, String role) {
        return Jwts.builder()
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + EXPIRE))
                .claim("userId", userId)
                .claim("username", username)
                .claim("role", role)
                .signWith(KEY)
                .compact();
    }

    /** 解析 token，返回所有 claims */
    public static Claims parseToken(String token) {
        try {
            return Jwts.parser().verifyWith(KEY).build()
                    .parseSignedClaims(token).getPayload();
        } catch (Exception e) {
            return null;
        }
    }

    /** 是否过期 */
    public static boolean isExpired(String token) {
        Claims claims = parseToken(token);
        if (claims == null) return true;
        return claims.getExpiration().before(new Date());
    }

    /** 获取 userId */
    public static Long getUserId(String token) {
        Claims claims = parseToken(token);
        return claims == null ? null : claims.get("userId", Long.class);
    }
}
