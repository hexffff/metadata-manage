/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.hxf.api.dto.chat.ChatMessageResponse
 *  org.springframework.stereotype.Component
 */
package com.hxf.chat.memory;

import com.hxf.api.dto.chat.ChatMessageResponse;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ChatMemoryCompressor {
    public String compress(List<ChatMessageResponse> messages) {
        if (messages == null || messages.isEmpty()) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        int max = Math.min(messages.size(), 24);
        for (int i = 0; i < max; ++i) {
            Object content;
            ChatMessageResponse message = messages.get(i);
            String role = "assistant".equalsIgnoreCase(message.getRole()) ? "AI" : "用户";
            Object object = content = message.getContent() == null ? "" : message.getContent().trim();
            if (((String) content).length() > 120) {
                content = ((String) content).substring(0, 120) + "...";
            }
            builder.append(role).append(": ").append((String) content).append("\n");
        }
        String text = builder.toString().trim();
        if (text.length() > 1500) {
            return text.substring(0, 1500);
        }
        return text;
    }
}
