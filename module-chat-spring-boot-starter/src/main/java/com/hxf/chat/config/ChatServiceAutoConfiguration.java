package com.hxf.chat.config;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.util.StringUtils;

import com.hxf.chat.monitor.ChatMetrics;
import com.hxf.chat.security.ContentSecurityFilter;
import com.hxf.chat.service.ChatService;
import com.hxf.chat.service.impl.DefaultChatService;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;

/**
 * Chat 服务自动配置。
 */
@AutoConfiguration
@EnableConfigurationProperties(ChatServiceProperties.class)
@Import(ChatMemoryConfig.class)
public class ChatServiceAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public ChatClient.Builder chatClientBuilder(ChatModel chatModel,
                                                ChatServiceProperties properties,
                                                ObjectProvider<ChatServiceBuilderCustomizer> customizers,
                                                ApplicationContext applicationContext) {
        ChatClient.Builder builder = ChatClient.builder(chatModel);

        if (StringUtils.hasText(properties.getDefaultSystem())) {
            builder.defaultSystem(properties.getDefaultSystem());
        }
        if (properties.getDefaultOptions() != null) {
            builder.defaultOptions(properties.getDefaultOptions());
        }

        customizers.orderedStream().forEach(customizer -> customizer.customize(builder));
        return builder;
    }

    @Bean
    @ConditionalOnMissingBean
    public ChatService chatService(ChatClient.Builder builder,
                                   ChatMemory chatMemory,
                                   ObjectProvider<Advisor> advisors,
                                   ObjectProvider<ToolCallback> toolCallbacks,
                                   ObjectProvider<com.hxf.chat.rag.RagRetriever> ragRetrieverProvider,
                                   ObjectProvider<ChatMetrics> chatMetricsProvider,
                                   ObjectProvider<ContentSecurityFilter> contentSecurityFilterProvider,
                                   ChatServiceProperties properties) {
        List<Advisor> advisorList = advisors.orderedStream().toList();
        List<ToolCallback> toolCallbackList = toolCallbacks.orderedStream().toList();
        return new DefaultChatService(builder, chatMemory, advisorList, toolCallbackList,
                ragRetrieverProvider.getIfAvailable(),
                chatMetricsProvider.getIfAvailable(),
                contentSecurityFilterProvider.getIfAvailable(),
                properties);
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "chat.monitoring", name = "enabled", havingValue = "true", matchIfMissing = true)
    public ChatMetrics chatMetrics(ObjectProvider<MeterRegistry> meterRegistryProvider) {
        MeterRegistry meterRegistry = meterRegistryProvider.getIfAvailable(SimpleMeterRegistry::new);
        return new ChatMetrics(meterRegistry);
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "chat.security", name = "enabled", havingValue = "true", matchIfMissing = true)
    public ContentSecurityFilter contentSecurityFilter() {
        return new ContentSecurityFilter();
    }
}
