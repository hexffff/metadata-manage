# MCP 安全模块使用指南

## 概述

metadata-manage 项目现已集成完整的 MCP 安全模块，提供 Token 认证、鉴权、限流和审计功能。

## 核心功能

### 1. Token 认证
- **JWT Token**: Bearer Token 格式，适合长期 API 调用
- **API Key**: 简单的密钥格式，适合脚本和自动化工具

### 2. 权限管理
- 基于角色的访问控制（RBAC）
- 细粒度权限控制到 MCP 工具级别
- 预定义角色：admin、developer、viewer、api_user

### 3. 限流控制
- 基于令牌桶算法的 QPS 限流
- 支持 Token 级别和用户级别的限流
- 可配置的限流策略

### 4. 审计日志
- 完整的 API 调用审计
- MCP 工具调用追踪
- 请求响应详细记录

## 快速开始

### 1. 数据库初始化

安全模块会自动创建所需的表结构：
- `mm_mcp_token`: Token 管理表
- `mm_mcp_audit_log`: 审计日志表
- `mm_mcp_permission`: 权限定义表
- `mm_mcp_user_role`: 用户角色表
- `mm_mcp_token_stats`: Token 统计表

### 2. 创建管理员 Token

系统已预置一个测试用的管理员 Token：
- **Token**: `mcp_admin_token_20260319`
- **类型**: API Key
- **权限**: 所有权限（mcp:tool:*, mcp:api:*）
- **QPS 限制**: 1000
- **日请求限制**: 100000

### 3. 使用 Token 调用 MCP API

#### 使用 JWT Token（Bearer 认证）
```bash
curl -X POST http://localhost:8081/mcp/messages \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","method":"tools/list","id":1}'
```

#### 使用 API Key
```bash
curl -X POST http://localhost:8081/mcp/messages \
  -H "X-API-Key: YOUR_API_KEY" \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","method":"tools/list","id":1}'
```

或者使用 Authorization 头：
```bash
curl -X POST http://localhost:8081/mcp/messages \
  -H "Authorization: ApiKey YOUR_API_KEY" \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","method":"tools/list","id":1}'
```

## Token 管理 API

### 创建 Token

**Endpoint**: `POST /api/token`

**Request**:
```json
{
  "userId": "user123",
  "username": "test_user",
  "tokenType": "api_key",
  "appId": "my_app",
  "appName": "My Application",
  "permissions": ["mcp:tool:query", "mcp:tool:execute"],
  "qpsLimit": 100,
  "dailyLimit": 10000,
  "expiresAt": "2026-12-31T23:59:59"
}
```

**Response**:
```json
{
  "success": true,
  "data": {
    "tokenId": "token_abc123",
    "token": "mcp_xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx",
    "userId": "user123",
    "username": "test_user",
    "tokenType": "api_key",
    "appId": "my_app",
    "appName": "My Application",
    "status": "active",
    "permissions": ["mcp:tool:query", "mcp:tool:execute"],
    "qpsLimit": 100,
    "dailyLimit": 10000,
    "issuedAt": "2026-03-19T10:00:00",
    "expiresAt": "2026-12-31T23:59:59"
  },
  "message": "Token created successfully"
}
```

**注意**: Token 值只在创建时返回一次，请妥善保存！

### 吊销 Token

**Endpoint**: `DELETE /api/token/{tokenId}?reason=reason_text`

**Response**:
```json
{
  "success": true,
  "message": "Token revoked successfully"
}
```

### 续期 Token

**Endpoint**: `PUT /api/token/{tokenId}/renew?expiresAt=2027-12-31T23:59:59`

**Response**:
```json
{
  "success": true,
  "message": "Token renewed successfully"
}
```

### 查询 Token 详情

**Endpoint**: `GET /api/token/{tokenId}`

**Response**:
```json
{
  "success": true,
  "data": {
    "id": "token_abc123",
    "userId": "user123",
    "username": "test_user",
    "tokenType": "api_key",
    "appId": "my_app",
    "appName": "My Application",
    "status": "active",
    "permissions": ["mcp:tool:query", "mcp:tool:execute"],
    "qpsLimit": 100,
    "dailyLimit": 10000,
    "issuedAt": "2026-03-19T10:00:00",
    "expiresAt": "2026-12-31T23:59:59",
    "lastUsedAt": "2026-03-19T15:30:00"
  }
}
```

### 查询用户 Token 列表

**Endpoint**: `GET /api/token/user/{userId}`

### 查询应用 Token 列表

**Endpoint**: `GET /api/token/app/{appId}`

### 删除 Token（物理删除）

**Endpoint**: `DELETE /api/token/{tokenId}/permanent`

**注意**: 物理删除不可逆，请谨慎操作！

## 权限说明

### 预定义权限

| 权限编码 | 资源类型 | 资源标识 | 说明 |
|---------|---------|---------|------|
| mcp:tool:query | tool | * | 查询所有工具 |
| mcp:tool:execute | tool | * | 执行所有工具 |
| mcp:tool:datasource:* | tool | datasource* | 数据源相关工具 |
| mcp:tool:metadata:* | tool | metadata* | 元数据相关工具 |
| mcp:api:token:create | api | /api/token | 创建 Token |
| mcp:api:token:manage | api | /api/token/* | 管理 Token |
| mcp:api:stats:view | api | /api/stats/* | 查看统计信息 |

### 预定义角色

| 角色编码 | 权限列表 | 说明 |
|---------|---------|------|
| admin | mcp:tool:*, mcp:api:* | 拥有所有权限 |
| developer | mcp:tool:query, mcp:tool:execute, mcp:tool:datasource:*, mcp:tool:metadata:* | 可以查询和执行工具 |
| viewer | mcp:tool:query, mcp:tool:datasource:*, mcp:tool:metadata:* | 只能查询工具信息 |
| api_user | mcp:tool:execute, mcp:tool:datasource:*, mcp:tool:metadata:* | 只能调用 API 执行工具 |

## 限流规则

### Token 级别限流
- 每个 Token 有独立的 QPS 限制（默认 100）
- 每个 Token 有每日请求限制（默认 10000）

### 用户级别限流
- 每个用户有总 QPS 限制（默认 1000）

### 限流响应
当请求超过限制时，返回 HTTP 429 Too Many Requests 状态码。

## 审计日志

### 记录内容
- 请求基本信息（IP、方法、路径、时间）
- Token 信息（Token ID、用户 ID）
- MCP 工具调用（工具名称、参数）
- 响应信息（状态码、响应大小、处理时长）
- 错误信息（如有）

### 查询审计日志
审计日志存储在 `mm_mcp_audit_log` 表中，可以通过 SQL 查询：

```sql
-- 查询某个 Token 的所有请求
SELECT * FROM mm_mcp_audit_log WHERE token_id = 'token_abc123' ORDER BY request_time DESC;

-- 查询某个用户的所有请求
SELECT * FROM mm_mcp_audit_log WHERE user_id = 'user123' ORDER BY request_time DESC;

-- 查询某个工具的所有调用
SELECT * FROM mm_mcp_audit_log WHERE tool_name = 'query_datasource' ORDER BY request_time DESC;

-- 统计每日请求量
SELECT DATE(request_time) as date, COUNT(*) as request_count 
FROM mm_mcp_audit_log 
GROUP BY DATE(request_time) 
ORDER BY date DESC;
```

## 配置说明

### 安全配置
在 `application.yml` 中添加：

```yaml
mcp:
  security:
    jwt-secret: your-secret-key-here-min-32-characters  # JWT 签名密钥
    jwt-expiration: 86400000  # JWT 过期时间（毫秒）
    api-key-prefix: mcp_  # API Key 前缀
    default-qps-limit: 100  # 默认 QPS 限制
    default-daily-limit: 10000  # 默认每日请求限制
    user-level-qps-limit: 1000  # 用户级别 QPS 限制
    whitelist-paths:
      - /actuator/health
      - /swagger-ui/
      - /v3/api-docs/
```

### 缓存配置
限流使用 Spring Cache，需要配置缓存管理器：

```yaml
spring:
  cache:
    type: caffeine
    caffeine:
      spec: maximumSize=10000,expireAfterAccess=3600s
```

## 生产环境建议

### 1. 安全加固
- 使用强 JWT 密钥（至少 32 个字符）
- 定期轮换 JWT 密钥
- 使用 HTTPS 传输 Token
- 启用 CORS 限制

### 2. 监控告警
- 监控限流触发次数
- 监控异常 Token 使用
- 设置审计日志告警规则

### 3. 性能优化
- 根据负载调整限流配置
- 优化数据库索引
- 配置合适的缓存策略

### 4. 删除测试数据
生产环境部署前，删除测试 Token：

```sql
DELETE FROM mm_mcp_token WHERE id = 'token_001';
```

## 故障排查

### Token 验证失败
- 检查 Token 是否正确
- 检查 Token 是否过期
- 检查 Token 是否被吊销

### 权限不足
- 检查 Token 的权限列表
- 确认所需权限已授予
- 检查权限格式是否正确

### 限流触发
- 检查 QPS 限制配置
- 优化请求频率
- 申请提高限额

### 审计日志丢失
- 检查数据库连接
- 确认异步日志记录正常
- 查看应用日志排查错误

## 测试示例

### 测试 Token 认证
```bash
# 使用预置的管理员 Token
curl -X POST http://localhost:8081/mcp/messages \
  -H "X-API-Key: mcp_admin_token_20260319" \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","method":"tools/list","id":1}'
```

### 测试权限控制
```bash
# 创建一个只有查询权限的 Token
curl -X POST http://localhost:8081/api/token \
  -H "X-API-Key: mcp_admin_token_20260319" \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "test_user",
    "username": "Test User",
    "tokenType": "api_key",
    "appId": "test_app",
    "permissions": ["mcp:tool:query"]
  }'
```

### 测试限流
```bash
# 快速发送多个请求测试限流
for i in {1..200}; do
  curl -X POST http://localhost:8081/mcp/messages \
    -H "X-API-Key: YOUR_TOKEN" \
    -H "Content-Type: application/json" \
    -d '{"jsonrpc":"2.0","method":"tools/list","id":'$i'}' &
done
```

## 支持

如有问题，请查看：
- 应用日志：`logs/` 目录
- 审计日志：`mm_mcp_audit_log` 表
- 错误信息：HTTP 响应或应用日志
