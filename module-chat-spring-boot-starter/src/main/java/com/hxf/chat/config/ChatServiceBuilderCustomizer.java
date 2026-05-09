package com.hxf.chat.config;

import org.springframework.ai.chat.client.ChatClient;

@FunctionalInterface
public interface ChatServiceBuilderCustomizer {
   
     void customize(ChatClient.Builder builder);
}
