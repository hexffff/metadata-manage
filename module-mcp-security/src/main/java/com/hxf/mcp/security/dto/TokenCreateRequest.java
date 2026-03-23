package com.hxf.mcp.security.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Token 创建请求 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TokenCreateRequest {

    /**
     * 用户 ID
     */
    @NotBlank(message = "用户ID不能为空")
    private String userId;

    /**
     * 用户名
     */
    @NotBlank(message = "用户名不能为空")
    private String username;

    /**
     * 应用 ID
     */
    @NotBlank(message = "应用ID不能为空")
    private String appId;

    /**
     * 应用名称
     */
    @NotBlank(message = "应用名称不能为空")
    private String appName;

    /**
     * Token 类型: jwt/api_key
     */
    @NotBlank(message = "Token类型不能为空")
    private String tokenType;

    /**
     * 权限列表
     */
    private List<String> permissions;

    /**
     * QPS 限制
     */
    private Integer qpsLimit;

    /**
     * 每日请求限制
     */
    private Integer dailyLimit;

    /**
     * 过期时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expiresAt;

    /**
     * 扩展元数据（JSON）
     */
    private String metadata;
}
