package com.hxf.mcp.security.config;

import com.hxf.mcp.security.filter.JwtAuthenticationFilter;
import com.hxf.mcp.security.filter.ApiKeyAuthenticationFilter;
import com.hxf.mcp.security.handler.SecurityExceptionHandler;
import com.hxf.mcp.security.service.ReactiveUserDetailsService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;

/**
 * Spring Security WebFlux 配置
 */
@Slf4j
@Configuration
@EnableWebFluxSecurity
@EnableReactiveMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final McpSecurityProperties securityProperties;
    private final ReactiveUserDetailsService userDetailsService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final ApiKeyAuthenticationFilter apiKeyAuthenticationFilter;
    private final SecurityExceptionHandler securityExceptionHandler;

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        log.info("Configuring MCP Security WebFlux chain");

        http
            // 禁用 CSRF（API 场景不需要）
            .csrf(ServerHttpSecurity.CsrfSpec::disable)

            // 禁用 CORS（根据需要配置）
            .cors(ServerHttpSecurity.CorsSpec::disable)

            // 配置异常处理
            .exceptionHandling(exception -> exception
                .authenticationEntryPoint(securityExceptionHandler)
                .accessDeniedHandler(securityExceptionHandler)
            )

            // 配置授权规则
            .authorizeExchange(exchanges -> exchanges
                // 白名单路径允许匿名访问
                .pathMatchers(HttpMethod.GET, securityProperties.getWhitelistPaths()).permitAll()
                // 其他所有请求需要认证
                .anyExchange().authenticated()
            )

            // 禁用会话（使用无状态 Token 认证）
            .securityContextRepository(NoOpServerSecurityContextRepository.getInstance())

            // 添加认证过滤器
            .addFilterBefore(jwtAuthenticationFilter, SecurityWebFiltersOrder.HTTP_BASIC)
            .addFilterBefore(apiKeyAuthenticationFilter, SecurityWebFiltersOrder.HTTP_BASIC);

        return http.build();
    }

    /**
     * 密码编码器
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
