package com.hxf.mcp.security.service;

import com.hxf.mcp.security.config.McpSecurityProperties;
import com.hxf.mcp.security.dto.TokenCreateRequest;
import com.hxf.mcp.security.dto.TokenResponse;
import com.hxf.mcp.security.entity.McpToken;
import com.hxf.mcp.security.mapper.McpTokenMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;

/**
 * Token 管理服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TokenService {

    private final McpTokenMapper tokenMapper;
    private final JwtService jwtService;
    private final McpSecurityProperties securityProperties;

    /**
     * 创建 Token
     *
     * @param request Token 创建请求
     * @param createdBy 创建人
     * @return Token 响应
     */
    @Transactional
    public TokenResponse createToken(TokenCreateRequest request, String createdBy) {
        log.info("Creating token for user: {}, app: {}", request.getUserId(), request.getAppId());

        // 生成 Token
        String rawToken = generateRawToken(request.getTokenType());
        String tokenHash = hashToken(rawToken);

        // 构建 Token 实体
        McpToken token = McpToken.builder()
                .id(generateTokenId())
                .tokenHash(tokenHash)
                .userId(request.getUserId())
                .username(request.getUsername())
                .tokenType(request.getTokenType())
                .appId(request.getAppId())
                .appName(request.getAppName())
                .status("active")
                .permissions(convertPermissionsToJson(request.getPermissions()))
                .qpsLimit(request.getQpsLimit() != null ? request.getQpsLimit() : securityProperties.getDefaultQpsLimit())
                .dailyLimit(request.getDailyLimit() != null ? request.getDailyLimit() : securityProperties.getDefaultDailyLimit())
                .issuedAt(LocalDateTime.now())
                .expiresAt(request.getExpiresAt())
                .createdBy(createdBy)
                .metadata(request.getMetadata())
                .build();

        // 如果是 JWT 类型，生成 JWT Token
        String finalToken = rawToken;
        if ("jwt".equalsIgnoreCase(request.getTokenType())) {
            finalToken = jwtService.generateToken(
                    request.getUserId(),
                    request.getUsername(),
                    request.getAppId(),
                    request.getPermissions()
            );
        }

        // 保存到数据库
        tokenMapper.insert(token);

        log.info("Token created successfully: {}", token.getId());

        // 返回响应（只返回一次原始 Token）
        return TokenResponse.builder()
                .tokenId(token.getId())
                .token(finalToken)
                .userId(token.getUserId())
                .username(token.getUsername())
                .tokenType(token.getTokenType())
                .appId(token.getAppId())
                .appName(token.getAppName())
                .status(token.getStatus())
                .permissions(request.getPermissions())
                .qpsLimit(token.getQpsLimit())
                .dailyLimit(token.getDailyLimit())
                .issuedAt(token.getIssuedAt())
                .expiresAt(token.getExpiresAt())
                .build();
    }

    /**
     * 验证 Token
     *
     * @param token Token 字符串
     * @return Token 实体
     */
    public McpToken validateToken(String token) {
        String tokenHash = hashToken(token);
        McpToken mcpToken = tokenMapper.selectByTokenHash(tokenHash);

        if (mcpToken == null) {
            log.warn("Token not found: {}", maskToken(token));
            return null;
        }

        // 检查状态
        if (!mcpToken.isActive()) {
            log.warn("Token is not active: {}, status: {}", mcpToken.getId(), mcpToken.getStatus());
            return null;
        }

        // 对于 JWT 类型，额外验证 JWT 签名和过期时间
        if ("jwt".equalsIgnoreCase(mcpToken.getTokenType())) {
            if (!jwtService.validateToken(token)) {
                log.warn("JWT Token validation failed: {}", mcpToken.getId());
                return null;
            }
        }

        // 更新最后使用时间
        tokenMapper.updateLastUsedAt(mcpToken.getId(), LocalDateTime.now());

        return mcpToken;
    }

    /**
     * 吊销 Token
     *
     * @param tokenId Token ID
     * @param revokeReason 吊销原因
     * @param revokedBy 吊销人
     * @return 是否成功
     */
    @Transactional
    public boolean revokeToken(String tokenId, String revokeReason, String revokedBy) {
        log.info("Revoking token: {}, reason: {}, by: {}", tokenId, revokeReason, revokedBy);

        McpToken token = tokenMapper.selectById(tokenId);
        if (token == null) {
            log.warn("Token not found: {}", tokenId);
            return false;
        }

        int updated = tokenMapper.updateStatus(tokenId, "revoked", LocalDateTime.now(), revokeReason);
        boolean success = updated > 0;

        if (success) {
            log.info("Token revoked successfully: {}", tokenId);
        } else {
            log.error("Failed to revoke token: {}", tokenId);
        }

        return success;
    }

    /**
     * 续期 Token
     *
     * @param tokenId Token ID
     * @param newExpiryDate 新的过期时间
     * @return 是否成功
     */
    @Transactional
    public boolean renewToken(String tokenId, LocalDateTime newExpiryDate) {
        log.info("Renewing token: {}, new expiry: {}", tokenId, newExpiryDate);

        McpToken token = tokenMapper.selectById(tokenId);
        if (token == null) {
            log.warn("Token not found: {}", tokenId);
            return false;
        }

        int updated = tokenMapper.updateExpiresAt(tokenId, newExpiryDate);
        boolean success = updated > 0;

        if (success) {
            log.info("Token renewed successfully: {}", tokenId);
        } else {
            log.error("Failed to renew token: {}", tokenId);
        }

        return success;
    }

    /**
     * 根据 Token ID 获取 Token 信息
     *
     * @param tokenId Token ID
     * @return Token 实体
     */
    public McpToken getTokenById(String tokenId) {
        return tokenMapper.selectById(tokenId);
    }

    /**
     * 根据用户 ID 获取 Token 列表
     *
     * @param userId 用户 ID
     * @return Token 列表
     */
    public List<McpToken> getTokensByUserId(String userId) {
        return tokenMapper.selectByUserId(userId);
    }

    /**
     * 根据应用 ID 获取 Token 列表
     *
     * @param appId 应用 ID
     * @return Token 列表
     */
    public List<McpToken> getTokensByAppId(String appId) {
        return tokenMapper.selectByAppId(appId);
    }

    /**
     * 删除 Token
     *
     * @param tokenId Token ID
     * @return 是否成功
     */
    @Transactional
    public boolean deleteToken(String tokenId) {
        log.info("Deleting token: {}", tokenId);

        int deleted = tokenMapper.deleteById(tokenId);
        boolean success = deleted > 0;

        if (success) {
            log.info("Token deleted successfully: {}", tokenId);
        } else {
            log.error("Failed to delete token: {}", tokenId);
        }

        return success;
    }

    /**
     * 生成原始 Token
     *
     * @param tokenType Token 类型
     * @return 原始 Token
     */
    private String generateRawToken(String tokenType) {
        if ("api_key".equalsIgnoreCase(tokenType)) {
            return securityProperties.getApiKeyPrefix() + RandomStringUtils.randomAlphanumeric(32);
        }
        // JWT 类型将由 JwtService 生成
        return "placeholder_jwt_" + RandomStringUtils.randomAlphanumeric(16);
    }

    /**
     * 生成 Token ID
     *
     * @return Token ID
     */
    private String generateTokenId() {
        return "token_" + RandomStringUtils.randomAlphanumeric(16);
    }

    /**
     * Hash Token（SHA256）
     *
     * @param token Token 字符串
     * @return Hash 值
     */
    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            log.error("SHA-256 algorithm not available", e);
            throw new RuntimeException("Failed to hash token", e);
        }
    }

    /**
     * 转换权限列表为 JSON
     *
     * @param permissions 权限列表
     * @return JSON 字符串
     */
    private String convertPermissionsToJson(List<String> permissions) {
        if (permissions == null || permissions.isEmpty()) {
            return "[]";
        }
        return com.alibaba.fastjson2.JSON.toJSONString(permissions);
    }

    /**
     * 脱敏 Token（只显示前 8 位和后 8 位）
     *
     * @param token Token 字符串
     * @return 脱敏后的 Token
     */
    private String maskToken(String token) {
        if (token == null || token.length() <= 16) {
            return "***";
        }
        return token.substring(0, 8) + "***" + token.substring(token.length() - 8);
    }
}
