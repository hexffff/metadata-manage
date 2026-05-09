package com.hxf.chat.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.lang.Nullable;
import org.springframework.util.StringUtils;

import com.hxf.chat.config.ChatServiceProperties;
import com.hxf.chat.monitor.ChatMetrics;
import com.hxf.chat.rag.RagRetriever;
import com.hxf.chat.security.ContentSecurityFilter;
import com.hxf.chat.security.ContentSecurityFilter.SecurityCheckResult;
import com.hxf.chat.service.ChatService;

import reactor.core.publisher.Flux;

/**
 * 默认 Chat 服务实现。
 * <p>
 * ChatMetrics、ContentSecurityFilter、RagRetriever 均为可选依赖，
 * 当对应功能未启用时，相关 Bean 不存在，此实现会自动跳过相关逻辑。
 */
public class DefaultChatService implements ChatService {

    private final ChatClient.Builder builder;
    private final ChatMemory chatMemory;
    private final List<Advisor> advisors;
    private final List<ToolCallback> toolCallbacks;
    private final ChatServiceProperties properties;
    @Nullable
    private final ChatMetrics chatMetrics;
    @Nullable
    private final ContentSecurityFilter contentSecurityFilter;
    @Nullable
    private final RagRetriever ragRetriever;

    private volatile ChatClient chatClient;

    public DefaultChatService(ChatClient.Builder builder,
                              ChatMemory chatMemory,
                              List<Advisor> advisors,
                              List<ToolCallback> toolCallbacks,
                              @Nullable RagRetriever ragRetriever,
                              @Nullable ChatMetrics chatMetrics,
                              @Nullable ContentSecurityFilter contentSecurityFilter,
                              ChatServiceProperties properties) {
        this.builder = builder;
        this.chatMemory = chatMemory;
        this.advisors = advisors;
        this.toolCallbacks = toolCallbacks != null ? toolCallbacks : new ArrayList<>();
        this.properties = properties;
        this.ragRetriever = ragRetriever;
        this.chatMetrics = chatMetrics;
        this.contentSecurityFilter = contentSecurityFilter;
    }

    @Override
    public String call(String userMessage) {
        return doCall(null, userMessage, null, null);
    }

    @Override
    public String call(String systemMessage, String userMessage) {
        return doCall(systemMessage, userMessage, null, null);
    }

    @Override
    public String call(String systemMessage, String userMessage, String conversationId) {
        return doCall(systemMessage, userMessage, conversationId, null);
    }

    @Override
    public String call(String userMessage, String systemMessage, String conversationId, Map<String, Object> toolContext) {
        return doCall(systemMessage, userMessage, conversationId, toolContext);
    }

    @Override
    public Flux<String> stream(String userMessage, String conversationId) {
        return stream(null, userMessage, conversationId);
    }

    @Override
    public Flux<String> stream(String systemMessage, String userMessage, String conversationId) {
        validateUserMessage(userMessage);
        String convId = normalizeConversationId(conversationId);
        safeRecordRequest(convId);
        long startTime = System.currentTimeMillis();

        String ragEnhancedSystemMessage = buildRagEnhancedSystemMessage(systemMessage, userMessage);

        ChatClient.ChatClientRequestSpec request = getChatClient().prompt();
        if (StringUtils.hasText(ragEnhancedSystemMessage)) {
            request.system(ragEnhancedSystemMessage);
        }

        return request.user(userMessage)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, convId))
                .stream()
                .content()
                .doOnComplete(() -> safeRecordSuccess(convId, System.currentTimeMillis() - startTime))
                .doOnError(error -> safeRecordFailure(convId, error.getClass().getSimpleName(),
                        System.currentTimeMillis() - startTime));
    }

    @Override
    public <T> T callForEntity(String userMessage, Class<T> entityClass, String conversationId) {
        validateUserMessage(userMessage);
        String convId = normalizeConversationId(conversationId);

        return getChatClient().prompt()
                .user(userMessage)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, convId))
                .call()
                .entity(entityClass);
    }

    @Override
    public ChatClient chatClient() {
        return getChatClient();
    }

    private String doCall(String systemMessage,
                          String userMessage,
                          String conversationId,
                          Map<String, Object> toolContext) {
        validateUserMessage(userMessage);
        String convId = normalizeConversationId(conversationId);
        safeRecordRequest(convId);
        long startTime = System.currentTimeMillis();

        try {
            ChatClient.ChatClientRequestSpec request = getChatClient().prompt();
            String ragEnhancedSystemMessage = buildRagEnhancedSystemMessage(systemMessage, userMessage);
            if (StringUtils.hasText(ragEnhancedSystemMessage)) {
                request.system(ragEnhancedSystemMessage);
            }

            request.user(userMessage)
                    .advisors(spec -> {
                        spec.param(ChatMemory.CONVERSATION_ID, convId);
                        if (toolContext != null && !toolContext.isEmpty()) {
                            toolContext.forEach(spec::param);
                        }
                    });

            String response = request.call().content();
            safeRecordSuccess(convId, System.currentTimeMillis() - startTime);
            return response;
        } catch (Exception ex) {
            safeRecordFailure(convId, ex.getClass().getSimpleName(), System.currentTimeMillis() - startTime);
            throw ex;
        }
    }

    // ========== 可选依赖的安全调用辅助方法 ==========

    /**
     * 安全记录请求数（Metrics 未启用时跳过）。
     */
    private void safeRecordRequest(String convId) {
        if (chatMetrics != null) {
            chatMetrics.recordRequest(convId);
        }
    }

    /**
     * 安全记录成功请求（Metrics 未启用时跳过）。
     */
    private void safeRecordSuccess(String convId, long durationMs) {
        if (chatMetrics != null) {
            chatMetrics.recordSuccess(convId, 0, durationMs);
        }
    }

    /**
     * 安全记录失败请求（Metrics 未启用时跳过）。
     */
    private void safeRecordFailure(String convId, String errorType, long durationMs) {
        if (chatMetrics != null) {
            chatMetrics.recordFailure(convId, errorType, durationMs);
        }
    }

    /**
     * 若 RAG 已启用且 RagRetriever 可用，将检索到的上下文注入系统提示词。
     */
    @Nullable
    private String buildRagEnhancedSystemMessage(@Nullable String systemMessage, String userMessage) {
        if (ragRetriever == null || !properties.getRag().isEnabled()) {
            return systemMessage;
        }
        RagRetriever.RagResult ragResult = ragRetriever.retrieve(userMessage, properties.getRag().getDefaultTopK());
        if (ragResult == null || !StringUtils.hasText(ragResult.context())) {
            return systemMessage;
        }
        String ragContext = "\n\n以下是与问题相关的元数据信息，请参考后回答：\n" + ragResult.context();
        if (StringUtils.hasText(systemMessage)) {
            return systemMessage + ragContext;
        }
        return ragContext.trim();
    }

    private void validateUserMessage(String userMessage) {
        if (!StringUtils.hasText(userMessage)) {
            throw new IllegalArgumentException("消息不能为空");
        }
        if (contentSecurityFilter != null) {
            SecurityCheckResult checkResult = contentSecurityFilter.check(userMessage);
            if (!checkResult.passed()) {
                throw new IllegalArgumentException(checkResult.reason());
            }
        }
    }

    private String normalizeConversationId(String conversationId) {
        return StringUtils.hasText(conversationId) ? conversationId : "anonymous";
    }

    private ChatClient getChatClient() {
        ChatClient local = this.chatClient;
        if (local == null) {
            synchronized (this) {
                local = this.chatClient;
                if (local == null) {
                    List<Advisor> defaultAdvisors = new ArrayList<>();
                    defaultAdvisors.add(MessageChatMemoryAdvisor.builder(chatMemory).build());
                    defaultAdvisors.addAll(advisors);
                    ChatClient.Builder builderWithConfig = builder.defaultAdvisors(defaultAdvisors.toArray(Advisor[]::new));

                    // 注册 ToolCallback
                    if (!toolCallbacks.isEmpty()) {
                        builderWithConfig.defaultToolCallbacks(toolCallbacks.toArray(ToolCallback[]::new));
                    }

                    local = builderWithConfig.build();
                    this.chatClient = local;
                }
            }
        }
        return local;
    }
}
