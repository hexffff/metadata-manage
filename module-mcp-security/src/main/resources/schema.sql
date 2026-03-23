-- ========================================
-- MCP 安全管理模块数据库表结构
-- ========================================

-- Token 管理表
DROP TABLE IF EXISTS `mm_mcp_token`;
CREATE TABLE `mm_mcp_token` (
    `id` VARCHAR(32) PRIMARY KEY COMMENT 'Token ID',
    `token_hash` VARCHAR(64) NOT NULL UNIQUE COMMENT 'Token哈希值（SHA256）',
    `user_id` VARCHAR(50) NOT NULL COMMENT '用户ID',
    `username` VARCHAR(100) NOT NULL COMMENT '用户名',
    `token_type` VARCHAR(20) NOT NULL COMMENT 'Token类型: jwt/api_key',
    `app_id` VARCHAR(50) NOT NULL COMMENT '应用ID',
    `app_name` VARCHAR(200) COMMENT '应用名称',
    `status` VARCHAR(20) NOT NULL DEFAULT 'active' COMMENT '状态: active/inactive/expired/revoked',
    `permissions` TEXT COMMENT '权限配置(JSON)',
    `rate_limit_config` JSON COMMENT '限流配置',
    `qps_limit` INT DEFAULT 100 COMMENT 'QPS限制',
    `daily_limit` INT DEFAULT 10000 COMMENT '每日请求限制',
    `issued_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '签发时间',
    `expires_at` TIMESTAMP NULL COMMENT '过期时间',
    `last_used_at` TIMESTAMP NULL COMMENT '最后使用时间',
    `created_by` VARCHAR(50) NOT NULL COMMENT '创建人',
    `revoked_at` TIMESTAMP NULL COMMENT '吊销时间',
    `revoke_reason` VARCHAR(200) COMMENT '吊销原因',
    `metadata` JSON COMMENT '扩展元数据',
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_app_id` (`app_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_expires_at` (`expires_at`),
    INDEX `idx_token_hash` (`token_hash`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='MCP Token管理表';

-- 审计日志表
DROP TABLE IF EXISTS `mm_mcp_audit_log`;
CREATE TABLE `mm_mcp_audit_log` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '审计日志ID',
    `request_id` VARCHAR(64) NOT NULL COMMENT '请求唯一标识',
    `token_id` VARCHAR(32) NOT NULL COMMENT 'Token ID',
    `user_id` VARCHAR(50) NOT NULL COMMENT '用户ID',
    `username` VARCHAR(100) NOT NULL COMMENT '用户名',
    `app_id` VARCHAR(50) COMMENT '应用ID',
    `client_ip` VARCHAR(45) NOT NULL COMMENT '客户端IP',
    `request_method` VARCHAR(10) NOT NULL COMMENT 'HTTP方法',
    `request_path` VARCHAR(500) NOT NULL COMMENT '请求路径',
    `request_params` TEXT COMMENT '请求参数',
    `tool_name` VARCHAR(200) COMMENT '调用的MCP工具名',
    `tool_args` TEXT COMMENT '工具参数',
    `response_status` INT COMMENT '响应状态码',
    `response_size` BIGINT COMMENT '响应大小(字节)',
    `error_message` TEXT COMMENT '错误信息',
    `request_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '请求时间',
    `response_time` TIMESTAMP NULL COMMENT '响应时间',
    `duration_ms` INT COMMENT '处理时长(毫秒)',
    `user_agent` VARCHAR(500) COMMENT 'User-Agent',
    INDEX `idx_token_id` (`token_id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_app_id` (`app_id`),
    INDEX `idx_request_time` (`request_time`),
    INDEX `idx_tool_name` (`tool_name`),
    INDEX `idx_request_id` (`request_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='MCP审计日志表';

-- 权限定义表
DROP TABLE IF EXISTS `mm_mcp_permission`;
CREATE TABLE `mm_mcp_permission` (
    `id` VARCHAR(32) PRIMARY KEY COMMENT '权限ID',
    `permission_code` VARCHAR(100) NOT NULL UNIQUE COMMENT '权限编码',
    `permission_name` VARCHAR(200) NOT NULL COMMENT '权限名称',
    `resource_type` VARCHAR(50) NOT NULL COMMENT '资源类型: tool/api',
    `resource_id` VARCHAR(200) COMMENT '资源标识',
    `description` TEXT COMMENT '权限描述',
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_permission_code` (`permission_code`),
    INDEX `idx_resource_type` (`resource_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='MCP权限定义表';

-- 用户角色表
DROP TABLE IF EXISTS `mm_mcp_user_role`;
CREATE TABLE `mm_mcp_user_role` (
    `id` VARCHAR(32) PRIMARY KEY COMMENT '角色ID',
    `role_code` VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    `role_name` VARCHAR(100) NOT NULL COMMENT '角色名称',
    `permissions` JSON COMMENT '权限列表(JSON数组)',
    `description` TEXT COMMENT '角色描述',
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色表';

-- Token 统计表
DROP TABLE IF EXISTS `mm_mcp_token_stats`;
CREATE TABLE `mm_mcp_token_stats` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '统计ID',
    `token_id` VARCHAR(32) NOT NULL COMMENT 'Token ID',
    `user_id` VARCHAR(50) NOT NULL COMMENT '用户ID',
    `app_id` VARCHAR(50) COMMENT '应用ID',
    `stat_date` DATE NOT NULL COMMENT '统计日期',
    `total_requests` INT DEFAULT 0 COMMENT '总请求数',
    `success_requests` INT DEFAULT 0 COMMENT '成功请求数',
    `failed_requests` INT DEFAULT 0 COMMENT '失败请求数',
    `total_duration_ms` BIGINT DEFAULT 0 COMMENT '总处理时长(毫秒)',
    `total_response_size` BIGINT DEFAULT 0 COMMENT '总响应大小(字节)',
    `peak_qps` INT DEFAULT 0 COMMENT '峰值QPS',
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY `uk_token_date` (`token_id`, `stat_date`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_stat_date` (`stat_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Token统计表';

-- 初始化权限数据
INSERT INTO `mm_mcp_permission` (`id`, `permission_code`, `permission_name`, `resource_type`, `resource_id`, `description`) VALUES
('perm_001', 'mcp:tool:query', '查询工具', 'tool', '*', '允许查询所有工具'),
('perm_002', 'mcp:tool:execute', '执行工具', 'tool', '*', '允许执行所有工具'),
('perm_003', 'mcp:tool:datasource:*', '数据源相关工具', 'tool', 'datasource*', '允许使用数据源相关工具'),
('perm_004', 'mcp:tool:metadata:*', '元数据相关工具', 'tool', 'metadata*', '允许使用元数据相关工具'),
('perm_005', 'mcp:api:token:create', '创建Token', 'api', '/api/token', '允许创建Token'),
('perm_006', 'mcp:api:token:manage', '管理Token', 'api', '/api/token/*', '允许管理Token'),
('perm_007', 'mcp:api:stats:view', '查看统计', 'api', '/api/stats/*', '允许查看统计信息');

-- 初始化角色数据
INSERT INTO `mm_mcp_user_role` (`id`, `role_code`, `role_name`, `permissions`, `description`) VALUES
('role_001', 'admin', '管理员', JSON_ARRAY('mcp:tool:*', 'mcp:api:*'), '拥有所有权限'),
('role_002', 'developer', '开发者', JSON_ARRAY('mcp:tool:query', 'mcp:tool:execute', 'mcp:tool:datasource:*', 'mcp:tool:metadata:*'), '可以查询和执行工具'),
('role_003', 'viewer', '只读用户', JSON_ARRAY('mcp:tool:query', 'mcp:tool:datasource:*', 'mcp:tool:metadata:*'), '只能查询工具信息'),
('role_004', 'api_user', 'API用户', JSON_ARRAY('mcp:tool:execute', 'mcp:tool:datasource:*', 'mcp:tool:metadata:*'), '只能调用API执行工具');

-- 创建默认管理员 Token（用于测试，生产环境应删除）
INSERT INTO `mm_mcp_token` (
    `id`, 
    `token_hash`, 
    `user_id`, 
    `username`, 
    `token_type`, 
    `app_id`, 
    `app_name`, 
    `status`,
    `permissions`,
    `qps_limit`,
    `daily_limit`,
    `created_by`
) VALUES (
    'token_001',
    SHA256('mcp_admin_token_20260319'),
    'admin',
    'admin',
    'api_key',
    'default_app',
    'Default Application',
    'active',
    JSON_ARRAY('mcp:tool:*', 'mcp:api:*'),
    1000,
    100000,
    'system'
);
