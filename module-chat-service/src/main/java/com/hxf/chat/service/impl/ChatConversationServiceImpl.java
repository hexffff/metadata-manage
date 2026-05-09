package com.hxf.chat.service.impl;

import com.hxf.api.dto.chat.ChatAnswerResponse;
import com.hxf.api.dto.chat.ChatAskRequest;
import com.hxf.api.dto.chat.ChatMessageResponse;
import com.hxf.api.dto.chat.ChatSessionResponse;
import com.hxf.chat.memory.ChatMemoryCompressor;
import com.hxf.chat.rag.MetadataSnapshotRagRetriever;
import com.hxf.chat.rag.RagRetriever;
import com.hxf.chat.service.ChatConversationService;
import com.hxf.chat.service.ChatService;
import com.hxf.chat.store.ChatSessionStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 业务对话服务实现
 *
 * 职责划分：
 * - ChatService (starter): 处理通用对话逻辑（ChatClient调用、ChatMemory管理）
 * - 本类: 业务层逻辑（RAG检索、会话存储、业务Prompt构建、对话压缩）
 */
@Service
public class ChatConversationServiceImpl implements ChatConversationService {

    private static final Logger log = LoggerFactory.getLogger(ChatConversationServiceImpl.class);

    /** 业务系统提示词 */
    private static final String SYSTEM_PROMPT = "你是数据库元数据管理助手。请严格基于已提供的元数据上下文回答，并在需要时调用已注册的 metadata MCP 工具获取实时元数据；如果信息不足要明确说明，并给出可执行下一步建议。";

    /** 通用Chat服务 (来自 module-chat-spring-boot-starter) */
    private final ChatService chatService;

    /** 会话存储 */
    private final ChatSessionStore chatSessionStore;

    /** RAG检索器 (业务特定：查询元数据快照表) */
    private final RagRetriever ragRetriever;

    /** 对话压缩器 */
    private final ChatMemoryCompressor chatMemoryCompressor;

    /** 配置参数 */
    private final int ragTopK;
    private final int maxMessageLength;
    private final int summaryTriggerSize;

    /** 已初始化记忆的会话集合 */
    private final Set<String> initializedMemorySessions = ConcurrentHashMap.newKeySet();

    public ChatConversationServiceImpl(
            ChatService chatService,
            ChatSessionStore chatSessionStore,
            RagRetriever ragRetriever,
            ChatMemoryCompressor chatMemoryCompressor,
            @Value("${chat.rag-top-k:5}") int ragTopK,
            @Value("${chat.max-message-length:4000}") int maxMessageLength,
            @Value("${chat.summary-trigger-size:30}") int summaryTriggerSize) {
        this.chatService = chatService;
        this.chatSessionStore = chatSessionStore;
        this.ragRetriever = ragRetriever;
        this.chatMemoryCompressor = chatMemoryCompressor;
        this.ragTopK = ragTopK;
        this.maxMessageLength = maxMessageLength;
        this.summaryTriggerSize = summaryTriggerSize;
    }

    // ========== 会话管理 (业务层职责) ==========

    @Override
    public ChatSessionResponse createSession(String title) {
        return chatSessionStore.createSession(title);
    }

    @Override
    public List<ChatSessionResponse> listSessions(Integer limit) {
        return chatSessionStore.listSessions(limit);
    }

    @Override
    public List<ChatMessageResponse> listMessages(String sessionId, Integer limit) {
        return chatSessionStore.listMessages(sessionId, limit);
    }

    @Override
    public void deleteSession(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            throw new IllegalArgumentException("会话ID不能为空");
        }
        chatSessionStore.deleteSession(sessionId);
        initializedMemorySessions.remove(sessionId);
    }

    // ========== 对话处理 ==========

    @Override
    public ChatAnswerResponse ask(ChatAskRequest request) {
        validateRequest(request);

        // 1. 确保会话存在
        String sessionId = chatSessionStore.ensureSession(
                request.getSessionId(),
                chatSessionStore.makeSessionTitle(request.getMessage()));

        // 2. 业务层: RAG检索获取元数据上下文
        RagRetriever.RagResult ragResult = ragRetriever.retrieve(request.getMessage(), ragTopK);

        // 3. 业务层: 构建业务Prompt
        String businessPrompt = buildBusinessPrompt(sessionId, request.getMessage(), ragResult.context());

        // 4. 委托给 ChatService 处理通用对话逻辑
        String answer = chatService.call(businessPrompt, SYSTEM_PROMPT, sessionId, null);

        if (answer == null || answer.isBlank()) {
            answer = "未获取到模型回复，请稍后重试。";
        }

        // 5. 业务层: 保存消息记录
        chatSessionStore.appendMessage(sessionId, "user", request.getMessage(), null);
        chatSessionStore.appendMessage(sessionId, "assistant", answer,
                String.join(",", ragResult.references()));

        // 6. 业务层: 可能触发对话压缩
        maybeCompressSummary(sessionId);

        // 7. 返回响应
        ChatAnswerResponse response = new ChatAnswerResponse();
        response.setSessionId(sessionId);
        response.setAnswer(answer);
        response.setReferences(ragResult.references());
        return response;
    }

    @Override
    public Flux<String> streamAsk(String sessionId, String message) {
        validateMessage(message);

        // 1. 确保会话存在
        String finalSessionId = chatSessionStore.ensureSession(
                sessionId,
                chatSessionStore.makeSessionTitle(message));

        // 2. 业务层: RAG检索
        RagRetriever.RagResult ragResult = ragRetriever.retrieve(message, ragTopK);

        // 3. 业务层: 构建业务Prompt
        String businessPrompt = buildBusinessPrompt(finalSessionId, message, ragResult.context());

        // 4. 委托给 ChatService 处理流式对话
        Flux<String> streamFlux = chatService.stream(SYSTEM_PROMPT, businessPrompt, finalSessionId);


        // 5. 流结束后处理 (保存消息等)
        final String[] finalAnswer = {""};
        return streamFlux
                .doOnNext(chunk -> finalAnswer[0] += chunk)
                .doOnComplete(() -> {
                    String answer = finalAnswer[0];
                    if (answer.isBlank()) {
                        answer = "未获取到模型流式回复，请稍后重试。";
                    }
                    chatSessionStore.appendMessage(finalSessionId, "user", message, null);
                    chatSessionStore.appendMessage(finalSessionId, "assistant", answer,
                            String.join(",", ragResult.references()));
                    maybeCompressSummary(finalSessionId);
                    log.info("chat stream completed, sessionId={}, answerLength={}", finalSessionId, answer.length());
                });
    }

    // ========== 业务方法 ==========

    /**
     * 验证请求
     */
    private void validateRequest(ChatAskRequest request) {
        if (request == null || request.getMessage() == null || request.getMessage().isBlank()) {
            throw new IllegalArgumentException("消息不能为空");
        }
        if (request.getMessage().length() > maxMessageLength) {
            throw new IllegalArgumentException("消息长度超过限制");
        }
    }

    /**
     * 验证消息
     */
    private void validateMessage(String message) {
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("消息不能为空");
        }
        if (message.length() > maxMessageLength) {
            throw new IllegalArgumentException("消息长度超过限制");
        }
    }

    /**
     * 构建业务Prompt
     * 包含：历史摘要、最近对话、RAG上下文、当前问题
     */
    private String buildBusinessPrompt(String sessionId, String question, String ragContext) {
        String summary = chatSessionStore.getSummary(sessionId);
        List<ChatMessageResponse> recentMessages = chatSessionStore.listMessages(sessionId, 10);

        StringBuilder history = new StringBuilder();
        for (ChatMessageResponse msg : recentMessages) {
            String role = "assistant".equalsIgnoreCase(msg.getRole()) ? "AI" : "用户";
            history.append(role).append(": ").append(msg.getContent()).append("\n");
        }

        return "【历史摘要】\n" + defaultText(summary) + "\n\n" +
               "【最近对话】\n" + defaultText(history.toString().trim()) + "\n\n" +
               "【RAG元数据上下文】\n" + defaultText(ragContext) + "\n\n" +
               "【当前问题】\n" + question + "\n\n" +
               "请结合上下文给出简洁、准确、可执行的中文回答。";
    }

    private String defaultText(String value) {
        return (value == null || value.isBlank()) ? "无" : value;
    }

    /**
     * 可能触发对话压缩
     */
    private void maybeCompressSummary(String sessionId) {
        int count = chatSessionStore.countMessages(sessionId);
        if (count >= summaryTriggerSize) {
            List<ChatMessageResponse> messages = chatSessionStore.listMessages(sessionId, summaryTriggerSize);
            String compressed = chatMemoryCompressor.compress(messages);
            chatSessionStore.updateSummary(sessionId, compressed);
            log.info("compressed conversation summary, sessionId={}, messageCount={}", sessionId, count);
        }
    }
}
