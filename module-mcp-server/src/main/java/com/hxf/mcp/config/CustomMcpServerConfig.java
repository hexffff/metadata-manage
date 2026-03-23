package com.hxf.mcp.config;

import java.util.Arrays;

import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.hxf.mcp.tool.DatasourceTools;
import com.hxf.mcp.tool.MetadataTools;
import com.hxf.mcp.tool.SqlGeneratorTools;

import lombok.extern.slf4j.Slf4j;

/**
 * MCP Server 手动配置类
 * 手动注册工具提供者
 */
@Configuration
@Slf4j
public class CustomMcpServerConfig {

        /**
         * 手动注册工具提供者
         */
        @Bean
        public ToolCallbackProvider toolCallbackProvider(
                        DatasourceTools datasourceTools,
                        MetadataTools metadataTools,
                        SqlGeneratorTools sqlGeneratorTools) {

                // 重要：不要在这里用反射统计，让 provider 去做
                MethodToolCallbackProvider provider = MethodToolCallbackProvider.builder()
                                .toolObjects(datasourceTools, metadataTools, sqlGeneratorTools)
                                .build();

                // 获取实际注册的工具数量来验证
                ToolCallback[] callbacks = provider.getToolCallbacks();
                log.info("Successfully registered {} tools via MethodToolCallbackProvider", callbacks.length);

                // 打印每个工具的名称以便验证
                Arrays.stream(callbacks)
                                .forEach(callback -> log.info("  - Registered tool: {}",
                                                callback.getToolDefinition().name()));

                return provider;
        }
}
