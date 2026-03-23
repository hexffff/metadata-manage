package com.hxf.mcp.security.filter;

import com.hxf.mcp.security.entity.McpToken;
import com.hxf.mcp.security.service.TokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.web.server.context.ServerSecurityContextRepository;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * JWT 认证过滤器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter implements org.springframework.web.server.WebFilter {

    private final TokenService tokenService;
    private final ServerSecurityContextRepository securityContextRepository;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, org.springframework.web.server.WebFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        
        // 跳过不需要认证的路径（如登录、健康检查等）
        if (isPublicPath(path)) {
            log.debug("Skipping JWT authentication for public path: {}", path);
            return chain.filter(exchange);
        }

        return extractToken(exchange)
                .flatMap(token -> authenticate(token, exchange))
                .flatMap(authentication -> {
                    SecurityContext context = new SecurityContextImpl(authentication);
                    return securityContextRepository.save(exchange, context)
                            .then(chain.filter(exchange));
                })
                .switchIfEmpty(chain.filter(exchange));
    }

    /**
     * 从请求中提取 JWT Token
     *
     * @param exchange ServerWebExchange
     * @return Token Mono
     */
    private Mono<String> extractToken(ServerWebExchange exchange) {
        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.debug("No Bearer token found in Authorization header");
            return Mono.empty();
        }

        String token = authHeader.substring(7);
        log.debug("Extracted JWT token: {}", maskToken(token));
        
        return Mono.just(token);
    }

    /**
     * 认证 Token
     *
     * @param token JWT Token
     * @param exchange ServerWebExchange
     * @return Authentication Mono
     */
    private Mono<Authentication> authenticate(String token, ServerWebExchange exchange) {
        return Mono.fromCallable(() -> tokenService.validateToken(token))
                .flatMap(mcpToken -> {
                    if (mcpToken == null) {
                        log.warn("JWT token validation failed");
                        return Mono.empty();
                    }

                    // 检查 Token 类型
                    if (!"jwt".equalsIgnoreCase(mcpToken.getTokenType())) {
                        log.debug("Token is not JWT type, skipping JWT authentication");
                        return Mono.empty();
                    }

                    log.info("JWT authentication successful for user: {}, app: {}", 
                            mcpToken.getUserId(), mcpToken.getAppId());

                    // 将 Token 信息存入 Attribute，供后续使用
                    exchange.getAttributes().put("mcpToken", mcpToken);
                    exchange.getAttributes().put("tokenId", mcpToken.getId());

                    // 创建认证对象
                    List<SimpleGrantedAuthority> authorities = mcpToken.getPermissionList().stream()
                            .map(permission -> new SimpleGrantedAuthority("PERM_" + permission))
                            .collect(Collectors.toList());

                    Authentication authentication = new UsernamePasswordAuthenticationToken(
                            mcpToken.getUserId(),
                            token,
                            authorities
                    );

                    return Mono.just(authentication);
                })
                .onErrorResume(e -> {
                    log.error("JWT authentication error: {}", e.getMessage());
                    return Mono.empty();
                });
    }

    /**
     * 判断是否为公开路径
     *
     * @param path 请求路径
     * @return 是否为公开路径
     */
    private boolean isPublicPath(String path) {
        return path.startsWith("/actuator/") ||
               path.startsWith("/swagger-ui/") ||
               path.startsWith("/v3/api-docs/") ||
               path.startsWith("/swagger-resources/") ||
               path.equals("/") ||
               path.equals("/favicon.ico");
    }

    /**
     * 脱敏 Token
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
