package com.hxf.chat.config;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Chat 服务配置属性
 * 
 * 支持的配置项：
 * 1. 默认系统提示词
 * 2. 模型默认选项
 * 3. 限流配置
 * 4. 重试配置
 * 5. RAG 配置
 * 6. 记忆配置
 * 7. 安全配置
 */
@ConfigurationProperties(prefix = "chat")
public class ChatServiceProperties {

    // ========== 基础配置 ==========
    
    /** 默认系统提示词 */
    private String defaultSystem;
    
    /** 默认模型选项 */
    private ChatOptions defaultOptions;
    
    /** 是否启用流式响应 */
    private boolean streamEnabled = true;
    
    // ========== 限流配置 ==========
    
    private RateLimitConfig rateLimit = new RateLimitConfig();
    
    // ========== 重试配置 ==========
    
    private RetryConfig retry = new RetryConfig();
    
    // ========== RAG 配置 ==========
    
    private RagConfig rag = new RagConfig();
    
    // ========== 记忆配置 ==========
    
    private MemoryConfig memory = new MemoryConfig();
    
    // ========== 安全配置 ==========
    
    private SecurityConfig security = new SecurityConfig();
    
    // ========== 监控配置 ==========
    
    private MonitoringConfig monitoring = new MonitoringConfig();
    
    // ========== Getters & Setters ==========

    public String getDefaultSystem() {
        return defaultSystem;
    }

    public void setDefaultSystem(String defaultSystem) {
        this.defaultSystem = defaultSystem;
    }

    public ChatOptions getDefaultOptions() {
        return defaultOptions;
    }

    public void setDefaultOptions(ChatOptions defaultOptions) {
        this.defaultOptions = defaultOptions;
    }

    public boolean isStreamEnabled() {
        return streamEnabled;
    }

    public void setStreamEnabled(boolean streamEnabled) {
        this.streamEnabled = streamEnabled;
    }

    public RateLimitConfig getRateLimit() {
        return rateLimit;
    }

    public void setRateLimit(RateLimitConfig rateLimit) {
        this.rateLimit = rateLimit;
    }

    public RetryConfig getRetry() {
        return retry;
    }

    public void setRetry(RetryConfig retry) {
        this.retry = retry;
    }

    public RagConfig getRag() {
        return rag;
    }

    public void setRag(RagConfig rag) {
        this.rag = rag;
    }

    public MemoryConfig getMemory() {
        return memory;
    }

    public void setMemory(MemoryConfig memory) {
        this.memory = memory;
    }

    public SecurityConfig getSecurity() {
        return security;
    }

    public void setSecurity(SecurityConfig security) {
        this.security = security;
    }

    public MonitoringConfig getMonitoring() {
        return monitoring;
    }

    public void setMonitoring(MonitoringConfig monitoring) {
        this.monitoring = monitoring;
    }

    // ========== 内部配置类 ==========

    /**
     * 限流配置
     */
    @lombok.Data
    public static class RateLimitConfig {
        /** 是否启用限流 */
        private boolean enabled = true;
        /** 窗口内最大请求数 */
        private int maxRequestsPerWindow = 60;
        /** 窗口大小（秒） */
        private int windowSizeSeconds = 60;
        /** 超出限制时的提示消息 */
        private String exceededMessage = "请求过于频繁，请稍后再试";
    }

    /**
     * 重试配置
     */
    @lombok.Data
    public static class RetryConfig {
        /** 是否启用重试 */
        private boolean enabled = true;
        /** 最大重试次数 */
        private int maxRetries = 3;
        /** 基础延迟（毫秒） */
        private long baseDelayMs = 1000;
        /** 退避乘数 */
        private double backoffMultiplier = 2.0;
        /** 最大延迟（毫秒） */
        private long maxDelayMs = 10000;
    }

    /**
     * RAG 配置
     */
    @lombok.Data
    public static class RagConfig {
        /** 是否启用 RAG */
        private boolean enabled = false;
        /** 默认检索数量 */
        private int defaultTopK = 5;
        /** 最小相关度分数 */
        private double minRelevanceScore = 0.5;
        /** 是否启用来源标注 */
        private boolean includeSources = true;
        /** 知识库 ID（用于多知识库场景） */
        private String knowledgeBaseId;
    }

    /**
     * 记忆配置
     */
    @lombok.Data
    public static class MemoryConfig {
        /** 记忆类型: in-memory, redis, jdbc */
        private String type = "in-memory";
        /** 最大记忆消息数 */
        private int maxMessages = 100;
        /** 记忆过期时间 */
        private Duration ttl = Duration.ofDays(30);
        /** Redis 连接配置 */
        private RedisConfig redis = new RedisConfig();
    }

    /**
     * Redis 配置
     */
    @lombok.Data
    public static class RedisConfig {
        private String host = "localhost";
        private int port = 6379;
        private String password;
        private int database = 0;
        private int timeout = 2000;
    }

    /**
     * 安全配置
     */
    @lombok.Data
    public static class SecurityConfig {
        /** 是否启用安全过滤 */
        private boolean enabled = true;
        /** 是否启用敏感词过滤 */
        private boolean sensitiveWordFilterEnabled = true;
        /** 是否启用注入检测 */
        private boolean injectionDetectionEnabled = true;
        /** 是否阻止而非仅警告 */
        private boolean blockOnDetection = true;
        /** 自定义敏感词列表 */
        private List<String> customSensitiveWords;
    }

    /**
     * 监控配置
     */
    @lombok.Data
    public static class MonitoringConfig {
        /** 是否启用监控 */
        private boolean enabled = true;
        /** 是否启用详细日志 */
        private boolean detailedLogging = false;
        /** 请求超时时间（毫秒） */
        private long requestTimeoutMs = 60000;
    }
}
