package com.hxf.chat.config;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * ChatMemory 默认配置。
 */
@Configuration
public class ChatMemoryConfig {

    @Bean
    @ConditionalOnMissingBean(ChatMemory.class)
    public ChatMemory chatMemory(ChatServiceProperties properties) {
        int maxMessages = Math.max(1, properties.getMemory().getMaxMessages());
        return new InMemoryWindowChatMemory(maxMessages);
    }

    static final class InMemoryWindowChatMemory implements ChatMemory {

        private final int maxMessages;
        private final Map<String, Deque<Message>> conversations = new ConcurrentHashMap<>();

        InMemoryWindowChatMemory(int maxMessages) {
            this.maxMessages = maxMessages;
        }

        @Override
        public void add(String conversationId, List<Message> messages) {
            if (conversationId == null || messages == null || messages.isEmpty()) {
                return;
            }
            Deque<Message> queue = conversations.computeIfAbsent(conversationId, key -> new ArrayDeque<>());
            synchronized (queue) {
                for (Message message : messages) {
                    if (message != null) {
                        queue.addLast(message);
                    }
                }
                while (queue.size() > maxMessages) {
                    queue.removeFirst();
                }
            }
        }

        @Override
        public List<Message> get(String conversationId) {
            if (conversationId == null) {
                return List.of();
            }
            Deque<Message> queue = conversations.get(conversationId);
            if (queue == null) {
                return List.of();
            }
            synchronized (queue) {
                return new ArrayList<>(queue);
            }
        }

        @Override
        public void clear(String conversationId) {
            if (conversationId != null) {
                conversations.remove(conversationId);
            }
        }
    }
}
