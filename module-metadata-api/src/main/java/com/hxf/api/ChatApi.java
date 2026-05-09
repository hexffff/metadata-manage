package com.hxf.api;

import com.hxf.api.dto.chat.ChatAnswerResponse;
import com.hxf.api.dto.chat.ChatAskRequest;
import com.hxf.api.dto.chat.ChatMessageResponse;
import com.hxf.api.dto.chat.ChatSessionCreateRequest;
import com.hxf.api.dto.chat.ChatSessionResponse;
import com.hxf.api.dto.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RequestMapping({"/api/chat"})
public abstract interface ChatApi
{
    @Operation(summary="创建会话")
    @PostMapping({"/sessions"})
    public abstract ApiResponse<ChatSessionResponse> createSession(@RequestBody(required=false) ChatSessionCreateRequest paramChatSessionCreateRequest);

    @Operation(summary="会话列表")
    @GetMapping({"/sessions"})
    public abstract ApiResponse<List<ChatSessionResponse>> listSessions(@RequestParam(defaultValue="20") Integer paramInteger);

    @Operation(summary="会话消息历史")
    @GetMapping({"/sessions/{sessionId}/messages"})
    public abstract ApiResponse<List<ChatMessageResponse>> listMessages(@PathVariable String paramString, @RequestParam(defaultValue="100") Integer paramInteger);

    @Operation(summary="删除会话")
    @DeleteMapping({"/sessions/{sessionId}"})
    public abstract ApiResponse<Void> deleteSession(@PathVariable String paramString);

    @Operation(summary="同步问答")
    @PostMapping({"/ask"})
    public abstract ApiResponse<ChatAnswerResponse> ask(@RequestBody ChatAskRequest paramChatAskRequest);

    @Operation(summary="流式问答")
    @GetMapping(value={"/stream"}, produces={"text/event-stream"})
    public abstract SseEmitter streamAsk(@RequestParam String paramString1, @RequestParam String paramString2);
}
