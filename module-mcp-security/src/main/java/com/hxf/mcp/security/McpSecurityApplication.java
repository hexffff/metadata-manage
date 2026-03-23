package com.hxf.mcp.security;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * MCP Security 模块启动类
 * 注意：这是一个库模块，通常不需要独立运行
 * 可以用于测试和开发
 */
@SpringBootApplication
public class McpSecurityApplication {
    public static void main(String[] args) {
        SpringApplication.run(McpSecurityApplication.class, args);
    }
}
