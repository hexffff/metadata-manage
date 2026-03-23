package com.hxf.mcp.security.entity;

import com.alibaba.fastjson2.JSON;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * MCP Token 实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class McpToken {

    /**
     * Token ID
     */
    private String id;

    /**
     * Token 哈希值（SHA256）
     */
    private String tokenHash;

    /**
     * 用户 ID
     */
    private String userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * Token 类型: jwt/api_key
     */
    private String tokenType;

    /**
     * 应用 ID
     */
    private String appId;

    /**
     * 应用名称
     */
    private String appName;

    /**
     * 状态: active/inactive/expired/revoked
     */
    private String status;

    /**
     * 权限配置（JSON）
     */
    private String permissions;

    /**
     * 限流配置（JSON）
     */
    private String rateLimitConfig;

    /**
     * QPS 限制
     */
    private Integer qpsLimit;

    /**
     * 每日请求限制
     */
    private Integer dailyLimit;

    /**
     * 签发时间
     */
    private LocalDateTime issuedAt;

    /**
     * 过期时间
     */
    private LocalDateTime expiresAt;

    /**
     * 最后使用时间
     */
    private LocalDateTime lastUsedAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 吊销时间
     */
    private LocalDateTime revokedAt;

    /**
     * 吊销原因
     */
    private String revokeReason;

    /**
     * 扩展元数据（JSON）
     */
    private String metadata;

    /**
     * 获取权限列表
     */
    public List<String> getPermissionList() {
        if (permissions == null || permissions.isEmpty()) {
            return List.of();
        }
        return JSON.parseArray(permissions, String.class);
    }

    /**
     * 检查 Token 是否过期
     */
    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }

    /**
     * 检查 Token 是否可用
     */
    public boolean isActive() {
        return "active".equals(status) && !isExpired();
    }
}
