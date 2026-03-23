package com.hxf.mcp.security.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;

/**
 * MCP 安全配置属性
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "mcp.security")
public class McpSecurityProperties {

    /**
     * JWT 密钥
     */
    private String jwtSecret = "default-secret-key-change-in-production";

    /**
     * JWT 过期时间（毫秒），默认 7 天
     */
    private Long jwtExpiration = 604800000L;

    /**
     * API Key 前缀
     */
    private String apiKeyPrefix = "mcp_";

    /**
     * 是否启用限流
     */
    private Boolean rateLimitEnabled = true;

    /**
     * 默认 QPS 限制
     */
    private Integer defaultQpsLimit = 100;

    /**
     * 默认每日请求限制
     */
    private Integer defaultDailyLimit = 10000;

    /**
     * 是否启用审计日志
     */
    private Boolean auditEnabled = true;

    /**
     * Token 白名单路径（不需要认证）
     */
    private String[] whitelistPaths = {
        "/actuator/**",
        "/swagger-ui/**",
        "/v3/api-docs/**",
        "/swagger-resources/**"
    };
}
