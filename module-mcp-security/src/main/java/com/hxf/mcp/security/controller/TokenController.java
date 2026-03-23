package com.hxf.mcp.security.controller;

import com.hxf.mcp.security.dto.ApiResponse;
import com.hxf.mcp.security.dto.TokenCreateRequest;
import com.hxf.mcp.security.dto.TokenResponse;
import com.hxf.mcp.security.entity.McpToken;
import com.hxf.mcp.security.service.TokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Token 管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/token")
@RequiredArgsConstructor
@Tag(name = "Token Management", description = "MCP Token 管理接口")
public class TokenController {

    private final TokenService tokenService;

    /**
     * 创建 Token
     */
    @PostMapping
    @Operation(summary = "创建 Token", description = "创建新的 MCP Token")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Token 创建成功"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "请求参数错误"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未授权"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "权限不足")
    })
    @PreAuthorize("hasAuthority('PERM_mcp:api:token:create')")
    public Mono<ResponseEntity<ApiResponse<TokenResponse>>> createToken(
            @RequestBody TokenCreateRequest request,
            Authentication authentication) {
        
        return Mono.fromCallable(() -> {
            String createdBy = authentication != null ? authentication.getName() : "system";
            TokenResponse tokenResponse = tokenService.createToken(request, createdBy);
            
            log.info("Token created successfully by user: {}, tokenId: {}", 
                    createdBy, tokenResponse.getTokenId());
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success(tokenResponse, "Token created successfully"));
        });
    }

    /**
     * 吊销 Token
     */
    @DeleteMapping("/{tokenId}")
    @Operation(summary = "吊销 Token", description = "吊销指定的 Token")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Token 吊销成功"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Token 不存在"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未授权"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "权限不足")
    })
    @PreAuthorize("hasAuthority('PERM_mcp:api:token:manage')")
    public Mono<ResponseEntity<ApiResponse<Void>>> revokeToken(
            @Parameter(description = "Token ID") @PathVariable String tokenId,
            @Parameter(description = "吊销原因") @RequestParam(required = false) String reason,
            Authentication authentication) {
        
        return Mono.fromCallable(() -> {
            String revokedBy = authentication != null ? authentication.getName() : "system";
            boolean success = tokenService.revokeToken(tokenId, reason, revokedBy);
            
            if (success) {
                log.info("Token revoked successfully by user: {}, tokenId: {}", 
                        revokedBy, tokenId);
                return ResponseEntity.ok(ApiResponse.success(null, "Token revoked successfully"));
            } else {
                log.warn("Token not found for revocation: {}", tokenId);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Token not found"));
            }
        });
    }

    /**
     * 续期 Token
     */
    @PutMapping("/{tokenId}/renew")
    @Operation(summary = "续期 Token", description = "续期指定的 Token")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Token 续期成功"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Token 不存在"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未授权"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "权限不足")
    })
    @PreAuthorize("hasAuthority('PERM_mcp:api:token:manage')")
    public Mono<ResponseEntity<ApiResponse<Void>>> renewToken(
            @Parameter(description = "Token ID") @PathVariable String tokenId,
            @Parameter(description = "新的过期时间") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime expiresAt) {
        
        return Mono.fromCallable(() -> {
            boolean success = tokenService.renewToken(tokenId, expiresAt);
            
            if (success) {
                log.info("Token renewed successfully: {}, new expiry: {}", tokenId, expiresAt);
                return ResponseEntity.ok(ApiResponse.success(null, "Token renewed successfully"));
            } else {
                log.warn("Token not found for renewal: {}", tokenId);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Token not found"));
            }
        });
    }

    /**
     * 获取 Token 详情
     */
    @GetMapping("/{tokenId}")
    @Operation(summary = "获取 Token 详情", description = "获取指定 Token 的详细信息（不包含 Token 值）")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "获取成功"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Token 不存在"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未授权")
    })
    @PreAuthorize("hasAuthority('PERM_mcp:api:token:manage')")
    public Mono<ResponseEntity<ApiResponse<McpToken>>> getToken(
            @Parameter(description = "Token ID") @PathVariable String tokenId) {
        
        return Mono.fromCallable(() -> {
            McpToken token = tokenService.getTokenById(tokenId);
            
            if (token != null) {
                // 不返回 tokenHash 和敏感信息
                token.setTokenHash(null);
                return ResponseEntity.ok(ApiResponse.success(token));
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Token not found"));
            }
        });
    }

    /**
     * 根据用户 ID 获取 Token 列表
     */
    @GetMapping("/user/{userId}")
    @Operation(summary = "获取用户 Token 列表", description = "获取指定用户的所有 Token 列表")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "获取成功"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未授权"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "权限不足")
    })
    @PreAuthorize("hasAuthority('PERM_mcp:api:token:manage')")
    public Mono<ResponseEntity<ApiResponse<List<McpToken>>>> getTokensByUser(
            @Parameter(description = "用户 ID") @PathVariable String userId) {
        
        return Mono.fromCallable(() -> {
            List<McpToken> tokens = tokenService.getTokensByUserId(userId);
            
            // 不返回 tokenHash 和敏感信息
            tokens.forEach(token -> token.setTokenHash(null));
            
            return ResponseEntity.ok(ApiResponse.success(tokens));
        });
    }

    /**
     * 根据应用 ID 获取 Token 列表
     */
    @GetMapping("/app/{appId}")
    @Operation(summary = "获取应用 Token 列表", description = "获取指定应用的所有 Token 列表")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "获取成功"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未授权"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "权限不足")
    })
    @PreAuthorize("hasAuthority('PERM_mcp:api:token:manage')")
    public Mono<ResponseEntity<ApiResponse<List<McpToken>>>> getTokensByApp(
            @Parameter(description = "应用 ID") @PathVariable String appId) {
        
        return Mono.fromCallable(() -> {
            List<McpToken> tokens = tokenService.getTokensByAppId(appId);
            
            // 不返回 tokenHash 和敏感信息
            tokens.forEach(token -> token.setTokenHash(null));
            
            return ResponseEntity.ok(ApiResponse.success(tokens));
        });
    }

    /**
     * 删除 Token（物理删除）
     */
    @DeleteMapping("/{tokenId}/permanent")
    @Operation(summary = "永久删除 Token", description = "永久删除指定的 Token（慎用）")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "删除成功"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Token 不存在"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未授权"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "权限不足")
    })
    @PreAuthorize("hasAuthority('PERM_mcp:api:token:manage')")
    public Mono<ResponseEntity<ApiResponse<Void>>> deleteToken(
            @Parameter(description = "Token ID") @PathVariable String tokenId,
            Authentication authentication) {
        
        return Mono.fromCallable(() -> {
            String deletedBy = authentication != null ? authentication.getName() : "system";
            boolean success = tokenService.deleteToken(tokenId);
            
            if (success) {
                log.info("Token deleted permanently by user: {}, tokenId: {}", 
                        deletedBy, tokenId);
                return ResponseEntity.ok(ApiResponse.success(null, "Token deleted successfully"));
            } else {
                log.warn("Token not found for deletion: {}", tokenId);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Token not found"));
            }
        });
    }
}
