package com.hxf.chat.service;

import com.hxf.api.dto.chat.ChatAnswerResponse;
import com.hxf.api.dto.chat.ChatAskRequest;
import com.hxf.api.dto.chat.ChatMessageResponse;
import com.hxf.api.dto.chat.ChatSessionResponse;
import java.util.List;
import reactor.core.publisher.Flux;

public interface ChatConversationService {
    public ChatSessionResponse createSession(String var1);

    public List<ChatSessionResponse> listSessions(Integer var1);

    public List<ChatMessageResponse> listMessages(String var1, Integer var2);

    public void deleteSession(String var1);

    public ChatAnswerResponse ask(ChatAskRequest var1);

    public Flux<String> streamAsk(String var1, String var2);
}
