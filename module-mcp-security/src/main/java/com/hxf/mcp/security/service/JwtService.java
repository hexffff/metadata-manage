package com.hxf.mcp.security.service;

import com.hxf.mcp.security.config.McpSecurityProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT Token 服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JwtService {

    private final McpSecurityProperties securityProperties;

    /**
     * 生成 JWT Token
     *
     * @param claims Token 载荷
     * @return JWT Token 字符串
     */
    public String generateToken(Map<String, Object> claims, String subject, long expirationMillis) {
        SecretKey key = getSigningKey();
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiryDate = now.plusNanos(expirationMillis * 1_000_000);
        
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(convertToDate(now))
                .setExpiration(convertToDate(expiryDate))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * 生成带过期时间的 JWT Token
     *
     * @param userId 用户 ID
     * @param username 用户名
     * @param permissions 权限列表
     * @return JWT Token 字符串
     */
    public String generateToken(String userId, String username, String appId, Object permissions) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("appId", appId);
        claims.put("permissions", permissions);

        return generateToken(claims, userId, securityProperties.getJwtExpiration());
    }

    /**
     * 验证并解析 JWT Token
     *
     * @param token JWT Token 字符串
     * @return Claims 对象
     */
    public Claims parseToken(String token) {
        SecretKey key = getSigningKey();
        
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 验证 Token 是否有效
     *
     * @param token JWT Token 字符串
     * @return 是否有效
     */
    public boolean validateToken(String token) {
        try {
            Claims claims = parseToken(token);
            Date expiration = claims.getExpiration();
            return expiration.after(new Date());
        } catch (Exception e) {
            log.error("JWT Token validation failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 从 Token 中获取用户 ID
     *
     * @param token JWT Token 字符串
     * @return 用户 ID
     */
    public String extractUserId(String token) {
        Claims claims = parseToken(token);
        return claims.get("userId", String.class);
    }

    /**
     * 从 Token 中获取用户名
     *
     * @param token JWT Token 字符串
     * @return 用户名
     */
    public String extractUsername(String token) {
        Claims claims = parseToken(token);
        return claims.get("username", String.class);
    }

    /**
     * 从 Token 中获取应用 ID
     *
     * @param token JWT Token 字符串
     * @return 应用 ID
     */
    public String extractAppId(String token) {
        Claims claims = parseToken(token);
        return claims.get("appId", String.class);
    }

    /**
     * 从 Token 中获取权限
     *
     * @param token JWT Token 字符串
     * @return 权限列表
     */
    @SuppressWarnings("unchecked")
    public <T> T extractPermissions(String token) {
        Claims claims = parseToken(token);
        return (T) claims.get("permissions");
    }

    /**
     * 从 Token 中获取过期时间
     *
     * @param token JWT Token 字符串
     * @return 过期时间
     */
    public Date extractExpiration(String token) {
        Claims claims = parseToken(token);
        return claims.getExpiration();
    }

    /**
     * 获取签名密钥
     *
     * @return SecretKey 对象
     */
    private SecretKey getSigningKey() {
        String secret = securityProperties.getJwtSecret();
        if (secret.length() < 32) {
            log.warn("JWT secret key is too short (less than 32 characters). Using default secret for security.");
            secret = "default-secret-key-change-in-production-32chars!";
        }
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * LocalDateTime 转换为 Date
     *
     * @param dateTime LocalDateTime 对象
     * @return Date 对象
     */
    private Date convertToDate(LocalDateTime dateTime) {
        return Date.from(dateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 检查 Token 是否即将过期
     *
     * @param token JWT Token 字符串
     * @param thresholdMillis 阈值（毫秒）
     * @return 是否即将过期
     */
    public boolean isTokenExpiring(String token, long thresholdMillis) {
        try {
            Claims claims = parseToken(token);
            Date expiration = claims.getExpiration();
            long timeUntilExpiry = expiration.getTime() - System.currentTimeMillis();
            return timeUntilExpiry <= thresholdMillis;
        } catch (Exception e) {
            log.error("Failed to check token expiry: {}", e.getMessage());
            return true; // 如果无法解析，视为即将过期
        }
    }
}
