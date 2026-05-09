
package com.hxf.chat.controller;

import com.hxf.api.ChatApi;
import com.hxf.api.dto.chat.ChatAnswerResponse;
import com.hxf.api.dto.chat.ChatAskRequest;
import com.hxf.api.dto.chat.ChatMessageResponse;
import com.hxf.api.dto.chat.ChatSessionCreateRequest;
import com.hxf.api.dto.chat.ChatSessionResponse;
import com.hxf.api.dto.common.ApiResponse;
import com.hxf.chat.service.ChatConversationService;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
public class ChatController
        implements ChatApi {
    private final ChatConversationService chatConversationService;

    public ChatController(ChatConversationService chatConversationService) {
        this.chatConversationService = chatConversationService;
    }

    public ApiResponse<ChatSessionResponse> createSession(ChatSessionCreateRequest request) {
        String title = request == null ? null : request.getTitle();
        return ApiResponse.success(this.chatConversationService.createSession(title));
    }

    public ApiResponse<List<ChatSessionResponse>> listSessions(Integer limit) {
        return ApiResponse.success(this.chatConversationService.listSessions(limit));
    }

    public ApiResponse<List<ChatMessageResponse>> listMessages(String sessionId, Integer limit) {
        return ApiResponse.success(this.chatConversationService.listMessages(sessionId, limit));
    }

    public ApiResponse<Void> deleteSession(String sessionId) {
        this.chatConversationService.deleteSession(sessionId);
        return ApiResponse.success(null);
    }

    public ApiResponse<ChatAnswerResponse> ask(ChatAskRequest request) {
        return ApiResponse.success(this.chatConversationService.ask(request));
    }

    public SseEmitter streamAsk(String sessionId, String message) {
        SseEmitter emitter = new SseEmitter(Long.valueOf(0L));
        CompletableFuture.runAsync(() -> this.chatConversationService.streamAsk(sessionId, message).doOnNext(chunk -> {
            try {
                emitter.send(SseEmitter.event().name("message").data(chunk));
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        }).doOnError(error -> {
            try {
                emitter.send(SseEmitter.event().name("error").data((Object) error.getMessage()));
            } catch (IOException iOException) {
                // empty catch block
            }
            emitter.completeWithError(error);
        }).doOnComplete(() -> {
            try {
                emitter.send(SseEmitter.event().name("done").data((Object) "[DONE]"));
            } catch (IOException iOException) {
                // empty catch block
            }
            emitter.complete();
        }).blockLast());
        return emitter;
    }
}
