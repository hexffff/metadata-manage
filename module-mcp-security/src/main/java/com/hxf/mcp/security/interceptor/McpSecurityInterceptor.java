package com.hxf.mcp.security.interceptor;

import com.hxf.mcp.security.entity.McpToken;
import com.hxf.mcp.security.service.AuditService;
import com.hxf.mcp.security.service.RateLimitService;
import com.hxf.mcp.security.service.TokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * MCP 安全拦截器
 * 在 MCP 消息处理前后进行安全检查
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class McpSecurityInterceptor {

    private final TokenService tokenService;
    private final RateLimitService rateLimitService;
    private final AuditService auditService;

    /**
     * 预检查请求
     *
     * @param exchange ServerWebExchange
     * @return 是否允许继续处理
     */
    public Mono<Boolean> preHandle(ServerWebExchange exchange) {
        return Mono.fromCallable(() -> {
            // 从 Attribute 中获取 Token 信息
            McpToken token = exchange.getAttribute("mcpToken");
            
            if (token == null) {
                log.warn("No token found in request attributes");
                return false;
            }

            // 检查 Token 是否有效
            if (!token.isActive()) {
                log.warn("Token is not active: {}", token.getId());
                return false;
            }

            // 检查限流
            if (!rateLimitService.allowRequest(token)) {
                log.warn("Rate limit exceeded for token: {}", token.getId());
                exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
                return false;
            }

            log.debug("MCP security pre-check passed for token: {}", token.getId());
            return true;
        });
    }

    /**
     * 记录 MCP 工具调用
     *
     * @param exchange ServerWebExchange
     * @param toolName 工具名称
     * @param toolArgs 工具参数
     * @return 请求 ID
     */
    public Mono<String> logMcpToolCall(ServerWebExchange exchange, String toolName, String toolArgs) {
        return Mono.fromCallable(() -> {
            McpToken token = exchange.getAttribute("mcpToken");
            
            if (token == null) {
                log.warn("No token found for MCP tool call logging");
                return null;
            }

            String requestId = auditService.logMcpMessage(
                    token.getId(),
                    token.getUserId(),
                    toolName,
                    toolArgs,
                    exchange
            );

            // 将请求 ID 存入 Attribute，供后续使用
            if (requestId != null) {
                exchange.getAttributes().put("auditRequestId", requestId);
            }

            return requestId;
        });
    }

    /**
     * 检查工具权限
     *
     * @param exchange ServerWebExchange
     * @param toolName 工具名称
     * @return 是否有权限
     */
    public Mono<Boolean> checkToolPermission(ServerWebExchange exchange, String toolName) {
        return Mono.fromCallable(() -> {
            McpToken token = exchange.getAttribute("mcpToken");
            
            if (token == null) {
                log.warn("No token found for tool permission check");
                return false;
            }

            // 获取 Token 的权限列表
            var permissions = token.getPermissionList();
            
            if (permissions == null || permissions.isEmpty()) {
                log.warn("No permissions found for token: {}", token.getId());
                return false;
            }

            // 检查是否有工具级别的权限
            String toolPermission = "mcp:tool:" + toolName;
            String wildcardPermission = "mcp:tool:*";
            
            boolean hasPermission = permissions.contains(toolPermission) || 
                                   permissions.contains(wildcardPermission);

            if (!hasPermission) {
                log.warn("Permission denied for token: {}, tool: {}, required permission: {}", 
                        token.getId(), toolName, toolPermission);
            } else {
                log.debug("Permission granted for token: {}, tool: {}", 
                        token.getId(), toolName);
            }

            return hasPermission;
        });
    }

    /**
     * 验证 Token
     *
     * @param tokenString Token 字符串
     * @return Token 信息
     */
    public Mono<McpToken> validateToken(String tokenString) {
        return Mono.fromCallable(() -> tokenService.validateToken(tokenString))
                .flatMap(token -> {
                    if (token == null) {
                        return Mono.empty();
                    }
                    return Mono.just(token);
                });
    }

    /**
     * 在请求完成后更新审计日志
     *
     * @param exchange ServerWebExchange
     * @param status 响应状态
     * @param errorMessage 错误信息
     */
    public void afterCompletion(ServerWebExchange exchange, HttpStatus status, String errorMessage) {
        String requestId = exchange.getAttribute("auditRequestId");
        
        if (requestId != null) {
            auditService.logRequestEnd(requestId, status.value(), null, errorMessage);
        }
    }
}
