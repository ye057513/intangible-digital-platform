package com.digital.culture.common.jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expire}")
    private long expire; // 过期时间（秒）

    private SecretKey secretKey;

    @PostConstruct
    public void init() {
        // 初始化密钥
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    // 生成 token（包含 userId + role + username）
    public String generateToken(Long userId, Integer role, Integer adminType, String username) {
        Integer safeAdminType = adminType;
        if (role != null && role == 3 && (safeAdminType == null || safeAdminType < 1)) {
            safeAdminType = 1;
        }

        return Jwts.builder()
                .subject(userId.toString())
                .claim("role", role)
                .claim("adminType", safeAdminType)
                .claim("username", username)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expire * 1000))
                .signWith(secretKey)
                .compact();
    }

    // 校验 token 是否有效
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // 从 token 解析 userId
    public Long getUserIdFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return Long.parseLong(claims.getSubject());
    }

    // 从 token 解析角色
    public Integer getRoleFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        Object role = claims.get("role");
        return role != null ? (Integer) role : null;
    }

    // 从 token 解析管理员类型
    public Integer getAdminTypeFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        Object adminType = claims.get("adminType");
        return adminType != null ? (Integer) adminType : null;
    }

    // 从 token 解析用户名
    public String getUsernameFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return (String) claims.get("username");
    }
}