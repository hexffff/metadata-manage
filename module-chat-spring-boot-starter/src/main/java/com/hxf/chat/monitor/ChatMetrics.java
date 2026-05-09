package com.hxf.chat.monitor;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import jakarta.annotation.PostConstruct;

/**
 * Chat 监控指标收集器。
 */
public class ChatMetrics {

    private final MeterRegistry meterRegistry;
    private final Map<String, AtomicLong> conversationMessageCounts = new ConcurrentHashMap<>();

    private Counter requestCounter;
    private Counter successCounter;
    private Counter failureCounter;
    private Counter tokenCounter;
    private Timer responseTimer;

    public ChatMetrics(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    @PostConstruct
    public void init() {
        requestCounter = Counter.builder("chat.requests")
                .description("Total number of chat requests")
                .register(meterRegistry);
        successCounter = Counter.builder("chat.requests.success")
                .description("Number of successful chat requests")
                .register(meterRegistry);
        failureCounter = Counter.builder("chat.requests.failure")
                .description("Number of failed chat requests")
                .register(meterRegistry);
        tokenCounter = Counter.builder("chat.tokens")
                .description("Total tokens used")
                .register(meterRegistry);
        responseTimer = Timer.builder("chat.response.time")
                .description("Chat response time")
                .register(meterRegistry);
    }

    public void recordRequest(String conversationId) {
        requestCounter.increment();
        conversationMessageCounts.computeIfAbsent(conversationId, key -> new AtomicLong()).incrementAndGet();
    }

    public void recordSuccess(String conversationId, long tokenCount, long durationMs) {
        successCounter.increment();
        tokenCounter.increment(tokenCount);
        responseTimer.record(Duration.ofMillis(durationMs));
    }

    public void recordFailure(String conversationId, String errorType, long durationMs) {
        failureCounter.increment();
        responseTimer.record(Duration.ofMillis(durationMs));
        Counter.builder("chat.errors")
                .tag("type", errorType)
                .register(meterRegistry)
                .increment();
    }

    public void recordTokens(int promptTokens, int completionTokens) {
        Counter.builder("chat.tokens.prompt")
                .register(meterRegistry)
                .increment(promptTokens);
        Counter.builder("chat.tokens.completion")
                .register(meterRegistry)
                .increment(completionTokens);
    }

    public long getConversationMessageCount(String conversationId) {
        AtomicLong counter = conversationMessageCounts.get(conversationId);
        return counter != null ? counter.get() : 0L;
    }

    public MetricsSnapshot getSnapshot() {
        return new MetricsSnapshot(
                (long) requestCounter.count(),
                (long) successCounter.count(),
                (long) failureCounter.count(),
                (long) tokenCounter.count(),
                responseTimer.count(),
                responseTimer.mean(TimeUnit.MILLISECONDS),
                responseTimer.max(TimeUnit.MILLISECONDS),
                conversationMessageCounts.size());
    }

    public record MetricsSnapshot(long totalRequests,
                                  long successfulRequests,
                                  long failedRequests,
                                  long totalTokens,
                                  long responseCount,
                                  double avgResponseTimeMs,
                                  double maxResponseTimeMs,
                                  int activeConversations) {
        public double successRate() {
            return totalRequests > 0 ? (double) successfulRequests / totalRequests * 100D : 0D;
        }
    }
}
