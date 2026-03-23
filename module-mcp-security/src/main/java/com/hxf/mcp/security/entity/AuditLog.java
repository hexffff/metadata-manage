package com.hxf.mcp.security.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 审计日志实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLog {

    /**
     * 审计日志 ID
     */
    private Long id;

    /**
     * 请求唯一标识
     */
    private String requestId;

    /**
     * Token ID
     */
    private String tokenId;

    /**
     * 用户 ID
     */
    private String userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 应用 ID
     */
    private String appId;

    /**
     * 客户端 IP
     */
    private String clientIp;

    /**
     * HTTP 方法
     */
    private String requestMethod;

    /**
     * 请求路径
     */
    private String requestPath;

    /**
     * 请求参数
     */
    private String requestParams;

    /**
     * 调用的 MCP 工具名
     */
    private String toolName;

    /**
     * 工具参数
     */
    private String toolArgs;

    /**
     * 响应状态码
     */
    private Integer responseStatus;

    /**
     * 响应大小（字节）
     */
    private Long responseSize;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 请求时间
     */
    private LocalDateTime requestTime;

    /**
     * 响应时间
     */
    private LocalDateTime responseTime;

    /**
     * 处理时长（毫秒）
     */
    private Integer durationMs;

    /**
     * User-Agent
     */
    private String userAgent;
}
