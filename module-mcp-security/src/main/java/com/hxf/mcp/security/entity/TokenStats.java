package com.hxf.mcp.security.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Token 统计实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TokenStats {

    /**
     * 统计 ID
     */
    private Long id;

    /**
     * Token ID
     */
    private String tokenId;

    /**
     * 用户 ID
     */
    private String userId;

    /**
     * 应用 ID
     */
    private String appId;

    /**
     * 统计日期
     */
    private java.time.LocalDate statDate;

    /**
     * 总请求数
     */
    private Integer totalRequests;

    /**
     * 成功请求数
     */
    private Integer successRequests;

    /**
     * 失败请求数
     */
    private Integer failedRequests;

    /**
     * 总处理时长（毫秒）
     */
    private Long totalDurationMs;

    /**
     * 总响应大小（字节）
     */
    private Long totalResponseSize;

    /**
     * 峰值 QPS
     */
    private Integer peakQps;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
