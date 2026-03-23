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

import java.util.List;
import java.util.stream.Collectors;

/**
 * API Key 认证过滤器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ApiKeyAuthenticationFilter implements org.springframework.web.server.WebFilter {

    private final TokenService tokenService;
    private final ServerSecurityContextRepository securityContextRepository;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, org.springframework.web.server.WebFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        
        // 跳过不需要认证的路径
        if (isPublicPath(path)) {
            log.debug("Skipping API Key authentication for public path: {}", path);
            return chain.filter(exchange);
        }

        // 如果 JWT 已经认证成功，跳过 API Key 认证
        if (isAlreadyAuthenticated(exchange)) {
            log.debug("Already authenticated, skipping API Key authentication");
            return chain.filter(exchange);
        }

        return extractApiKey(exchange)
                .flatMap(apiKey -> authenticate(apiKey, exchange))
                .flatMap(authentication -> {
                    SecurityContext context = new SecurityContextImpl(authentication);
                    return securityContextRepository.save(exchange, context)
                            .then(chain.filter(exchange));
                })
                .switchIfEmpty(chain.filter(exchange));
    }

    /**
     * 从请求中提取 API Key
     *
     * @param exchange ServerWebExchange
     * @return API Key Mono
     */
    private Mono<String> extractApiKey(ServerWebExchange exchange) {
        // 优先从 X-API-Key 头获取
        String apiKey = exchange.getRequest().getHeaders().getFirst("X-API-Key");
        
        if (apiKey == null) {
            // 尝试从 Authorization 头获取（格式: ApiKey <key>）
            String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            if (authHeader != null && authHeader.startsWith("ApiKey ")) {
                apiKey = authHeader.substring(7);
            }
        }

        if (apiKey == null) {
            log.debug("No API Key found in request");
            return Mono.empty();
        }

        log.debug("Extracted API Key: {}", maskApiKey(apiKey));
        return Mono.just(apiKey);
    }

    /**
     * 认证 API Key
     *
     * @param apiKey API Key
     * @param exchange ServerWebExchange
     * @return Authentication Mono
     */
    private Mono<Authentication> authenticate(String apiKey, ServerWebExchange exchange) {
        return Mono.fromCallable(() -> tokenService.validateToken(apiKey))
                .flatMap(mcpToken -> {
                    if (mcpToken == null) {
                        log.warn("API Key validation failed");
                        return Mono.empty();
                    }

                    // 检查 Token 类型
                    if (!"api_key".equalsIgnoreCase(mcpToken.getTokenType())) {
                        log.debug("Token is not API Key type, skipping API Key authentication");
                        return Mono.empty();
                    }

                    log.info("API Key authentication successful for user: {}, app: {}", 
                            mcpToken.getUserId(), mcpToken.getAppId());

                    // 将 Token 信息存入 Attribute
                    exchange.getAttributes().put("mcpToken", mcpToken);
                    exchange.getAttributes().put("tokenId", mcpToken.getId());

                    // 创建认证对象
                    List<SimpleGrantedAuthority> authorities = mcpToken.getPermissionList().stream()
                            .map(permission -> new SimpleGrantedAuthority("PERM_" + permission))
                            .collect(Collectors.toList());

                    Authentication authentication = new UsernamePasswordAuthenticationToken(
                            mcpToken.getUserId(),
                            apiKey,
                            authorities
                    );

                    return Mono.just(authentication);
                })
                .onErrorResume(e -> {
                    log.error("API Key authentication error: {}", e.getMessage());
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
     * 检查是否已经认证
     *
     * @param exchange ServerWebExchange
     * @return 是否已认证
     */
    private boolean isAlreadyAuthenticated(ServerWebExchange exchange) {
        return exchange.getAttribute("mcpToken") != null;
    }

    /**
     * 脱敏 API Key
     *
     * @param apiKey API Key
     * @return 脱敏后的 API Key
     */
    private String maskApiKey(String apiKey) {
        if (apiKey == null || apiKey.length() <= 16) {
            return "***";
        }
        return apiKey.substring(0, 8) + "***" + apiKey.substring(apiKey.length() - 8);
    }
}
