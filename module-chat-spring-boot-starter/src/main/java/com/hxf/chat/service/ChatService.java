package com.hxf.chat.service;

import java.util.Map;
import java.util.function.Consumer;

import org.springframework.ai.chat.client.ChatClient;

import reactor.core.publisher.Flux;

/**
 * Chat 服务接口
 * 
 * 功能：
 * 1. 简单对话（无状态）
 * 2. 带系统提示的对话
 * 3. 带会话记忆的对话
 * 4. 支持 Tool/Function Calling
 * 5. 流式响应
 * 6. 结构化输出
 */
public interface ChatService {

    // ========== 基础对话 ==========

    /**
     * 简单对话（无状态，无记忆）
     */
    String call(String userMessage);

    /**
     * 带系统消息的对话
     */
    String call(String systemMessage, String userMessage);

    /**
     * 带对话记忆的对话（通过 conversationId 管理上下文）
     */
    String call(String systemMessage, String userMessage, String conversationId);

    // ========== 高级对话 ==========

    /**
     * 完整参数对话
     * @param userMessage 用户消息
     * @param systemMessage 系统消息（可选）
     * @param conversationId 会话ID，用于记忆管理（可选）
     * @param toolContext 工具执行上下文（可选，用于向工具传递额外数据）
     */
    String call(String userMessage, String systemMessage, String conversationId, Map<String, Object> toolContext);

    /**
     * 带回调的对话（支持实时处理响应）
     */
    default void callWithCallback(String userMessage, Consumer<String> onChunk, 
                                   Consumer<String> onComplete, Consumer<Throwable> onError) {
        stream(userMessage, null)
                .doOnNext(onChunk)
                .doOnComplete(() -> onComplete.accept(""))
                .doOnError(onError)
                .subscribe();
    }

    // ========== 流式对话 ==========

    /**
     * 流式对话（带记忆）
     */
    Flux<String> stream(String userMessage, String conversationId);

    /**
     * 带系统消息的流式对话
     */
    default Flux<String> stream(String systemMessage, String userMessage, String conversationId) {
        return stream(userMessage, conversationId);
    }

    // ========== 结构化输出 ==========

    /**
     * 结构化输出 - 返回指定类型的对象
     */
    <T> T callForEntity(String userMessage, Class<T> entityClass, String conversationId);

    /**
     * 结构化输出 - 带系统提示
     */
    default <T> T callForEntity(String systemMessage, String userMessage, 
                                Class<T> entityClass, String conversationId) {
        return callForEntity(userMessage, entityClass, conversationId);
    }

    // ========== 工具调用 ==========

    /**
     * 获取底层 ChatClient，用于高级定制
     */
    ChatClient chatClient();

    // ========== 工具类方法 ==========

    /**
     * 获取服务统计信息
     */
    default ChatStatistics getStatistics() {
        return new ChatStatistics(0, 0, 0);
    }

    /**
     * Chat 统计信息
     */
    record ChatStatistics(
            long totalRequests,
            long totalTokens,
            long activeConversations
    ) {}
}
