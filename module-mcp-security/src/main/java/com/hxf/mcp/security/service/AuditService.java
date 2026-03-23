package com.hxf.mcp.security.service;

import com.hxf.mcp.security.entity.AuditLog;
import com.hxf.mcp.security.mapper.AuditLogMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ServerWebExchange;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/**
 * 审计服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogMapper auditLogMapper;

    /**
     * 记录请求开始日志
     *
     * @param exchange ServerWebExchange
     * @param tokenId Token ID
     * @param userId 用户 ID
     * @return 请求 ID
     */
    @Async
    public String logRequestStart(ServerWebExchange exchange, String tokenId, String userId) {
        String requestId = UUID.randomUUID().toString();
        
        try {
            String clientIp = extractClientIp(exchange);
            String requestMethod = exchange.getRequest().getMethodValue();
            String requestPath = exchange.getRequest().getURI().getPath();
            String userAgent = exchange.getRequest().getHeaders().getFirst("User-Agent");

            AuditLog auditLog = AuditLog.builder()
                    .requestId(requestId)
                    .tokenId(tokenId)
                    .userId(userId)
                    .clientIp(clientIp)
                    .requestMethod(requestMethod)
                    .requestPath(requestPath)
                    .userAgent(userAgent)
                    .requestTime(LocalDateTime.now())
                    .build();

            auditLogMapper.insert(auditLog);
            
            log.debug("Request audit log created: requestId={}, userId={}, path={}", 
                    requestId, userId, requestPath);
            
        } catch (Exception e) {
            log.error("Failed to log request start: {}", e.getMessage(), e);
        }
        
        return requestId;
    }

    /**
     * 记录请求结束日志
     *
     * @param requestId 请求 ID
     * @param responseStatus 响应状态码
     * @param responseSize 响应大小
     * @param errorMessage 错误信息
     */
    @Async
    public void logRequestEnd(String requestId, Integer responseStatus, Long responseSize, String errorMessage) {
        if (requestId == null) {
            return;
        }

        try {
            AuditLog auditLog = auditLogMapper.selectByRequestId(requestId);
            if (auditLog == null) {
                log.warn("Audit log not found for requestId: {}", requestId);
                return;
            }

            LocalDateTime responseTime = LocalDateTime.now();
            long durationMs = 0;
            
            if (auditLog.getRequestTime() != null) {
                durationMs = ChronoUnit.MILLIS.between(auditLog.getRequestTime(), responseTime);
            }

            auditLog.setResponseStatus(responseStatus);
            auditLog.setResponseSize(responseSize);
            auditLog.setErrorMessage(errorMessage);
            auditLog.setResponseTime(responseTime);
            auditLog.setDurationMs((int) durationMs);

            auditLogMapper.updateResponse(auditLog);
            
            log.debug("Request audit log updated: requestId={}, status={}, duration={}ms", 
                    requestId, responseStatus, durationMs);
            
        } catch (Exception e) {
            log.error("Failed to log request end: {}", e.getMessage(), e);
        }
    }

    /**
     * 记录工具调用日志
     *
     * @param requestId 请求 ID
     * @param toolName 工具名称
     * @param toolArgs 工具参数
     */
    @Async
    public void logToolCall(String requestId, String toolName, String toolArgs) {
        if (requestId == null) {
            return;
        }

        try {
            auditLogMapper.updateToolCall(requestId, toolName, toolArgs);
            log.debug("Tool call logged: requestId={}, toolName={}", requestId, toolName);
        } catch (Exception e) {
            log.error("Failed to log tool call: {}", e.getMessage(), e);
        }
    }

    /**
     * 记录 MCP 消息日志
     *
     * @param tokenId Token ID
     * @param userId 用户 ID
     * @param toolName 工具名称
     * @param toolArgs 工具参数
     * @param exchange ServerWebExchange
     * @return 请求 ID
     */
    public String logMcpMessage(String tokenId, String userId, String toolName, String toolArgs, 
                                ServerWebExchange exchange) {
        String requestId = UUID.randomUUID().toString();
        
        try {
            String clientIp = extractClientIp(exchange);
            String requestMethod = exchange.getRequest().getMethodValue();
            String requestPath = exchange.getRequest().getURI().getPath();

            AuditLog auditLog = AuditLog.builder()
                    .requestId(requestId)
                    .tokenId(tokenId)
                    .userId(userId)
                    .clientIp(clientIp)
                    .requestMethod(requestMethod)
                    .requestPath(requestPath)
                    .toolName(toolName)
                    .toolArgs(toolArgs)
                    .requestTime(LocalDateTime.now())
                    .build();

            auditLogMapper.insert(auditLog);
            
            log.info("MCP message logged: requestId={}, userId={}, toolName={}", 
                    requestId, userId, toolName);
            
        } catch (Exception e) {
            log.error("Failed to log MCP message: {}", e.getMessage(), e);
        }
        
        return requestId;
    }

    /**
     * 提取客户端 IP
     *
     * @param exchange ServerWebExchange
     * @return 客户端 IP
     */
    private String extractClientIp(ServerWebExchange exchange) {
        String clientIp = null;

        // 从 X-Forwarded-For 头获取（如果有代理）
        clientIp = exchange.getRequest().getHeaders().getFirst("X-Forwarded-For");
        if (clientIp != null && !clientIp.isEmpty()) {
            // X-Forwarded-For 可能包含多个 IP，取第一个
            if (clientIp.contains(",")) {
                clientIp = clientIp.split(",")[0].trim();
            }
            return clientIp;
        }

        // 从 X-Real-IP 头获取
        clientIp = exchange.getRequest().getHeaders().getFirst("X-Real-IP");
        if (clientIp != null && !clientIp.isEmpty()) {
            return clientIp;
        }

        // 从远程地址获取
        InetSocketAddress remoteAddress = exchange.getRequest().getRemoteAddress();
        if (remoteAddress != null) {
            InetAddress address = remoteAddress.getAddress();
            if (address != null) {
                clientIp = address.getHostAddress();
            } else {
                clientIp = remoteAddress.getHostString();
            }
        }

        return clientIp != null ? clientIp : "unknown";
    }
}
