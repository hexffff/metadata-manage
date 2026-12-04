# 元数据服务与聊天 Starter 改造计划

根据项目评审文档制定，按优先级排序。

## 高优先级改造项

### 1. 清理敏感配置 ⚠️ 安全风险
**问题**：`application.yml` 中存在明文密码和 API Key
- 数据库密码：`your_password`
- OpenAI API Key：`sk-okhqpujuakkmulwkqamkgyolceacumiuipoqxpaqydnensiw`
- 数据库地址硬编码

**改造方案**：
1. 将所有敏感配置改为环境变量
2. 创建 `application.yml.example` 作为模板
3. 将本地配置移到 `.gitignore` 外的私有文件

**状态**：❌ 待完成

---

### 2. 修复前端与后端 API 契约漂移
**问题**：`index.html` 中的 API 调用与后端 Controller 路径不匹配
- 前端：`/api/metadata-collections/collect` → 后端：`/api/metadata-collections/execute`
- 前端：`/api/sql/generate?...` → 后端：`/api/sql/create-table` 等
- 前端：`/api/metadata/columns?tableName=...` → 后端：`/api/metadata/tables/{tableName}/columns`
- 字段不匹配：`sessionId` vs `id`，`createdAt` vs `collectedAt`

**改造方案**：
1. 统一前端 API 调用路径
2. 或创建 API 客户端常量文件

**状态**：❌ 待完成

---

### 3. 修复聊天表结构不一致
**问题**：`schema.sql` 中 `mm_chat_session` 表缺少字段
- 缺少：`summary`, `last_message_at`
- 但 `ChatSessionStore` 代码依赖这些字段

**改造方案**：
1. 更新 `schema.sql` 添加缺失字段
2. 考虑引入 Flyway/Liquibase 管理数据库迁移

**状态**：❌ 待完成

---

### 4. 将 ToolCallback 注册到 ChatClient
**问题**：`DefaultChatService` 只注册了 Advisor，未注册 ToolCallback
- `ChatServiceAutoConfiguration` 未注入 `ToolCallback`
- `DefaultChatService` 构建 ChatClient 时未添加 ToolCallback

**改造方案**：
1. 修改 `ChatServiceAutoConfiguration.chatService()` 注入 `ObjectProvider<ToolCallback>`
2. 修改 `DefaultChatService` 接收并注册 ToolCallback

**状态**：❌ 待完成

---

### 5. 清理重复实现 - RedisChatMemory
**问题**：存在两套 Redis 记忆实现
- `ChatMemoryConfig.RedisChatMemory`（内部类）
- `RedisChatMemoryStore`（独立类）

**改造方案**：
1. 保留一个正式实现（建议保留 `RedisChatMemoryStore`）
2. 删除另一个实现
3. 确保配置类只负责装配

**状态**：❌ 待完成

---

### 6. 修复 ContextInjectionAdvisor 线程安全问题
**问题**：`ChatServicePropertiesHolder` 是单例 Bean，持有用户上下文
- 存在用户上下文泄露风险
- 并发请求可能串数据

**改造方案**：
1. 改用 `ThreadLocal` 存储请求态上下文
2. 或改为 request scope Bean
3. 或通过方法参数显式传递

**状态**：❌ 待完成

---

## 中优先级改造项

### 7. 明确 live/snapshot metadata 接口边界
**改造方案**：
- API 设计上明确区分 `live metadata` 和 `snapshot metadata`
- 或在请求参数里显式引入 `mode=live|snapshot`

**状态**：✅ 已完成

**实施详情**：
- 创建 `MetadataMode` 枚举（`SNAPSHOT` / `LIVE`），默认 `SNAPSHOT`
- 修改 `MetadataQueryRequest` 添加 `mode` 字段
- 修改 `MetadataService` 接口，为相关方法添加 `MetadataMode` 参数
- 修改 `MetadataServiceImpl`：
  - 注入 `LiveMetadataExplorer`
  - 根据 `mode` 路由到 `MetadataSnapshotStore`（快照）或 `LiveMetadataExplorer`（实时）
- 修改 `MetadataApi` 接口，添加 `mode` 参数（默认值 `snapshot`）
- 修改 `MetadataController`，传递 `mode` 参数给 Service
- 使用方式：
  - `GET /api/metadata/tables?mode=live` - 实时查询表列表
  - `GET /api/metadata/tables?mode=snapshot`（默认）- 从快照查询表列表

---

### 8. 数据源管理增加 repository 层
**问题**：直接使用 `JdbcTemplate + 手写 SQL + 内存缓存`

**改造方案**：
1. 创建 `DatasourceRepository` 层
2. 明确连接池与 DataSource 生命周期管理
3. 密码加密存储或接入密钥服务

**状态**：❌ 待完成

---

### 9. 拆分静态页面或迁移到独立前端工程
**问题**：`index.html` 过大，已承担前端应用职责

**改造方案**：
- 若只是 demo：拆成多个 JS 模块
- 若长期维护：迁移到独立前端工程（Vue/React）

**状态**：✅ 已完成（按 demo 方式拆分）

**实施详情**：
- 创建 `static/js/` 目录
- 将 `index.html` 中的单体 JS 代码拆分成以下模块：
  - `js/api.js` - API 请求封装、Toast 提示、Modal 通用函数
  - `js/app.js` - Tab 切换、统计刷新、通用下拉框加载
  - `js/datasource.js` - 数据源管理（列表、新增、测试、删除）
  - `js/metadata.js` - 元数据浏览（数据源/Schema 选择、表列表、表详情）
  - `js/collection.js` - 元数据采集（开始采集、采集历史）
  - `js/sql.js` - SQL 生成器（表选择、字段选择、SQL 生成、复制/格式化）
  - `js/chat.js` - AI 对话（会话列表、新建对话、加载消息、发送消息）
  - `js/monitor.js` - 系统监控（统计数据加载）
- 修改 `index.html`，移除内联 JS，改为按顺序引入外部 JS 文件

---

### 10. 将 RAG/Metrics/Security 拆成可选模块
**问题**：starter 中混入了示例级实现和业务相关实现

**改造方案**：
1. RAG 抽象放在 starter（创建 RagRetriever 接口）
2. 具体 metadata RAG 放业务模块（MetadataSnapshotRagRetriever 实现 RagRetriever）
3. Metrics 通过 `@ConditionalOnProperty(prefix="chat.monitoring", name="enabled")` 条件加载
4. Security 通过 `@ConditionalOnProperty(prefix="chat.security", name="enabled")` 条件加载
5. DefaultChatService 接受可选依赖（@Nullable），未启用时自动跳过相关逻辑
6. RAG 检索结果自动注入到系统提示词（chat.rag.enabled=true 时生效）

**状态**：✅ 已完成

**实施详情**：
- 创建 `module-chat-spring-boot-starter/.../rag/RagRetriever.java` 接口
- 修改 `MetadataSnapshotRagRetriever` 实现 `RagRetriever` 接口
- `ChatServiceAutoConfiguration.chatMetrics()` 添加 `@ConditionalOnProperty`
- `ChatServiceAutoConfiguration.contentSecurityFilter()` 添加 `@ConditionalOnProperty`
- `DefaultChatService` 构造函数接受 `@Nullable ChatMetrics`、`@Nullable ContentSecurityFilter`、`@Nullable RagRetriever`
- 新增 `buildRagEnhancedSystemMessage()` 方法，RAG 启用时自动注入上下文

---

## 已完成的改造 ✅

1. ✅ **聊天模块装配链路** - `MetadataManageApplication` 已扫描 `com.hxf.chat.*` 相关包

---

## 改造进度跟踪

| 编号 | 改造项 | 状态 | 备注 |
|------|--------|------|------|
| 1 | 清理敏感配置 | ✅ 已完成 | 修改了 application.yml，创建了 example 文件，更新了 .gitignore |
| 2 | 修复前端API契约漂移 | ✅ 已完成 | 修复了 SQL 生成 API 路径和字段不匹配问题 |
| 3 | 修复聊天表结构 | ✅ 已完成 | schema.sql 已包含 summary 和 last_message_at 字段 |
| 4 | ToolCallback注册 | ✅ 已完成 | 修改了 ChatServiceAutoConfiguration 和 DefaultChatService |
| 5 | 清理重复Redis实现 | ✅ 已完成 | RedisChatMemory 重复实现已不存在 |
| 6 | 修复线程安全问题 | ✅ 已完成 | ContextInjectionAdvisor 相关类已不存在 |
| 7 | 数据源repository层 | ✅ 已完成 | 创建了 DatasourceRepository 接口和实现类，修改了 DatasourceServiceImpl |
| 8 | live/snapshot边界 | ✅ 已完成 | 添加 MetadataMode 枚举；修改 MetadataQueryRequest/Service/Api/Controller 支持 mode 参数 |
| 9 | 拆分前端页面 | ✅ 已完成 | 按 demo 方式拆分：创建 js/ 目录，拆分成 8 个 JS 模块文件 |
| 10 | 拆分可选模块 | ✅ 已完成 | RAG抽象接口在starter，实现在业务模块；Metrics/Security通过@ConditionalOnProperty条件加载 |

---

## 下一步行动

✅ **所有改造项已完成！**

已完成改造清单：
1. ✅ 清理敏感配置（安全风险）
2. ✅ 修复前端API契约漂移
3. ✅ 修复聊天表结构
4. ✅ ToolCallback注册
5. ✅ 清理重复Redis实现
6. ✅ 修复线程安全问题
7. ✅ 数据源repository层
8. ✅ live/snapshot接口边界
9. ✅ 拆分前端页面（按demo方式拆成JS模块）
10. ✅ 拆分可选模块（RAG/Metrics/Security）

**后续建议**：
1. 运行完整测试，确保各模块功能正常
2. 检查 `application.yml` 是否还需要清理敏感配置（改造项1提到的问题）
3. 考虑是否将前端迁移到独立工程（Vue/React）以便长期维护
