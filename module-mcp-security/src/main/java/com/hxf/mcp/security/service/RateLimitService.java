package com.hxf.mcp.security.service;

import com.hxf.mcp.security.config.McpSecurityProperties;
import com.hxf.mcp.security.entity.McpToken;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Bucket4j;
import io.github.bucket4j.Refill;
import io.github.bucket4j.distributed.proxy.ProxyManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.function.Supplier;

/**
 * 限流服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RateLimitService {

    private final CacheManager cacheManager;
    private final McpSecurityProperties securityProperties;

    /**
     * 检查是否允许请求
     *
     * @param token Token 信息
     * @return 是否允许请求
     */
    public boolean allowRequest(McpToken token) {
        if (token == null) {
            log.warn("Token is null, denying request");
            return false;
        }

        // 获取 Token 级别的限流配置
        Bucket tokenBucket = getTokenBucket(token);
        boolean allowed = tokenBucket.tryConsume(1);

        if (!allowed) {
            log.warn("Rate limit exceeded for token: {}, user: {}, qpsLimit: {}", 
                    token.getId(), token.getUserId(), token.getQpsLimit());
        } else {
            log.debug("Request allowed for token: {}, remaining tokens: {}", 
                    token.getId(), tokenBucket.getAvailableTokens());
        }

        return allowed;
    }

    /**
     * 获取或创建 Token 级别的令牌桶
     *
     * @param token Token 信息
     * @return Bucket 对象
     */
    private Bucket getTokenBucket(McpToken token) {
        Cache cache = cacheManager.getCache("rateLimitBuckets");
        if (cache == null) {
            log.error("Rate limit cache not found");
            throw new RuntimeException("Rate limit cache not configured");
        }

        String cacheKey = "token:" + token.getId();
        Bucket bucket = cache.get(cacheKey, Bucket.class);

        if (bucket == null) {
            log.info("Creating new bucket for token: {}, qpsLimit: {}", 
                    token.getId(), token.getQpsLimit());
            bucket = createTokenBucket(token);
            cache.put(cacheKey, bucket);
        }

        return bucket;
    }

    /**
     * 创建 Token 级别的令牌桶
     *
     * @param token Token 信息
     * @return Bucket 对象
     */
    private Bucket createTokenBucket(McpToken token) {
        // 使用 Token 配置的 QPS 限制，如果没有则使用全局默认值
        int qpsLimit = token.getQpsLimit() != null ? token.getQpsLimit() : securityProperties.getDefaultQpsLimit();
        
        // 每秒补充令牌
        Refill refill = Refill.intervally(qpsLimit, Duration.ofSeconds(1));
        
        // 桶容量等于 QPS 限制
        return Bucket4j.builder()
                .addLimit(limit -> limit.capacity(qpsLimit).refill(refill))
                .build();
    }

    /**
     * 获取用户级别的令牌桶（用于限制用户总请求数）
     *
     * @param userId 用户 ID
     * @return Bucket 对象
     */
    private Bucket getUserBucket(String userId) {
        Cache cache = cacheManager.getCache("rateLimitBuckets");
        if (cache == null) {
            log.error("Rate limit cache not found");
            throw new RuntimeException("Rate limit cache not configured");
        }

        String cacheKey = "user:" + userId;
        Bucket bucket = cache.get(cacheKey, Bucket.class);

        if (bucket == null) {
            log.info("Creating new bucket for user: {}", userId);
            bucket = createUserBucket(userId);
            cache.put(cacheKey, bucket);
        }

        return bucket;
    }

    /**
     * 创建用户级别的令牌桶
     *
     * @param userId 用户 ID
     * @return Bucket 对象
     */
    private Bucket createUserBucket(String userId) {
        // 使用全局配置的用户级别 QPS 限制
        int userQpsLimit = securityProperties.getUserLevelQpsLimit();
        
        Refill refill = Refill.intervally(userQpsLimit, Duration.ofSeconds(1));
        
        return Bucket4j.builder()
                .addLimit(limit -> limit.capacity(userQpsLimit).refill(refill))
                .build();
    }

    /**
     * 清理过期的桶缓存
     */
    public void cleanupExpiredBuckets() {
        Cache cache = cacheManager.getCache("rateLimitBuckets");
        if (cache == null) {
            return;
        }

        log.info("Cleaning up expired rate limit buckets");
        cache.clear();
    }
}
