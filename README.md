# Metadata Manage

> 通用数据库元数据管理平台 - 支持多数据源配置、元数据抽取、SQL生成三大核心功能

## 项目简介

Metadata Manage 是一个功能强大的数据库元数据管理平台，旨在解决多数据源环境下的元数据统一管理和SQL跨数据库兼容性问题。平台支持主流数据库类型，提供统一的API接口，方便集成到各类应用系统中。

### 核心功能

- **数据源配置管理** - 支持多种数据库类型的连接配置和管理
- **元数据抽取** - 自动抽取数据库Schema、表、字段、索引、外键等元数据
- **SQL生成** - 根据元数据自动生成跨数据库兼容的DDL、DML、DQL语句

## 技术架构

### 技术栈

| 技术类型 | 选型 |
|---------|------|
| 开发语言 | Java 17 |
| 框架 | Spring Boot 3.5.1 |
| ORM框架 | MyBatis 3.0.4 |
| AI 集成 | Spring AI 1.1.3 (MCP Server) |
| 数据库 | MySQL 8.0+ |
| API文档 | SpringDoc OpenAPI 2.5.0 |
| 构建工具 | Maven 3.x |

### 模块架构

```
metadata-manage/
├── component-dbDialect/          # 数据库方言组件
│   ├── MySQL方言实现
│   ├── PostgreSQL方言实现
│   ├── Oracle方言实现
│   ├── SQL Server方言实现
│   ├── SQLite方言实现
│   └── 其他数据库方言
├── component-dbModel/            # 数据模型组件
│   ├── Database
│   ├── Schema
│   ├── Table
│   ├── Column
│   ├── Index
│   ├── ForeignKey
│   └── PrimaryKey
├── module-metadata-api/         # API接口定义模块
│   ├── DatasourceApi
│   ├── MetadataApi
│   ├── MetadataCollectionApi
│   └── SqlGeneratorApi
└── module-metadata-service/     # 核心服务实现模块
    ├── DatasourceService
    ├── MetadataService
    ├── MetadataCollectionService
    └── SqlGeneratorService
```

## 功能特性

### 1. 数据源配置管理

支持多数据源的统一配置和管理，提供完整的数据源生命周期管理。

#### 功能点
- ✅ 数据源增删改查
- ✅ 数据源连接测试
- ✅ 默认数据源设置
- ✅ 数据源启用/禁用
- ✅ 系统预设数据源保护
- ✅ 自动数据库类型识别

#### 支持的数据库类型

| 数据库 | JDBC驱动 | 支持状态 |
|--------|---------|---------|
| MySQL | com.mysql.cj.jdbc.Driver | ✅ 完全支持 |
| PostgreSQL | org.postgresql.Driver | ✅ 完全支持 |
| Oracle | oracle.jdbc.OracleDriver | ✅ 完全支持 |
| SQL Server | com.microsoft.sqlserver.jdbc.SQLServerDriver | ✅ 完全支持 |
| SQLite | org.sqlite.JDBC | ✅ 完全支持 |
| DB2 | com.ibm.db2.jcc.DB2Driver | ✅ 完全支持 |
| Sybase | com.sybase.jdbc4.jdbc.SybDriver | ✅ 完全支持 |
| Hive | org.apache.hive.jdbc.HiveDriver | ✅ 完全支持 |
| Teradata | com.teradata.jdbc.TDGSSDriver | ✅ 完全支持 |

#### API接口

```bash
# 新增数据源
POST /api/datasources

# 查询数据源列表
GET /api/datasources

# 查询数据源详情
GET /api/datasources/{id}

# 更新数据源
PUT /api/datasources/{id}

# 删除数据源
DELETE /api/datasources/{id}

# 测试数据源连接
POST /api/datasources/{id}/test
```

### 2. 元数据抽取

实时或定时抽取数据库元数据，支持Schema级别的细粒度采集。

#### 功能点
- ✅ 数据库信息抽取
- ✅ Schema列表获取
- ✅ 表列表获取
- ✅ 表结构详情（字段、类型、默认值、注释等）
- ✅ 主键信息
- ✅ 外键关系
- ✅ 索引信息
- ✅ 元数据快照存储
- ✅ 采集历史记录

#### API接口

```bash
# 获取数据库元数据
GET /api/metadata?datasourceId={id}&schemaName={schema}

# 获取Schema列表
GET /api/metadata/schemas?datasourceId={id}

# 获取表列表
GET /api/metadata/tables?datasourceId={id}&schemaName={schema}

# 获取表详情
GET /api/metadata/tables/{tableName}?datasourceId={id}&schemaName={schema}&include=columns,primaryKeys,foreignKeys,indexes

# 获取表字段
GET /api/metadata/tables/{tableName}/columns

# 获取表主键
GET /api/metadata/tables/{tableName}/primary-key

# 获取表外键
GET /api/metadata/tables/{tableName}/foreign-keys

# 获取表索引
GET /api/metadata/tables/{tableName}/indexes
```

#### 元数据采集管理

```bash
# 查询采集记录
GET /api/metadata-collections

# 查询源数据源Schema列表
GET /api/metadata-collections/source-schemas?datasourceId={id}

# 执行元数据采集
POST /api/metadata-collections/execute
```

### 3. SQL生成

基于元数据生成跨数据库兼容的SQL语句，解决不同数据库方言差异问题。

#### 功能点
- ✅ DDL语句生成（CREATE TABLE）
- ✅ DML语句生成（INSERT、UPDATE、DELETE）
- ✅ DQL语句生成（SELECT）
- ✅ 批量插入SQL生成
- ✅ 分页查询SQL生成
- ✅ 多数据库方言适配

#### API接口

```bash
# 生成创建表SQL
POST /api/sql/create-table

# 生成插入SQL
POST /api/sql/insert

# 生成查询SQL
POST /api/sql/select

# 生成更新SQL
POST /api/sql/update

# 生成删除SQL
POST /api/sql/delete
```

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+

### 数据库初始化

项目启动时会自动创建必要的表结构。默认数据库配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/test2?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
    driver-class-name: com.mysql.cj.jdbc.Driver
```

### 启动项目

```bash
# 克隆项目
git clone <repository-url>
cd metadata-manage

# 编译项目
mvn clean install

# 启动服务
cd module-metadata-service
mvn spring-boot:run
```

服务启动后访问：
- API文档：http://localhost:8080/swagger-ui.html
- OpenAPI JSON：http://localhost:8080/v3/api-docs

### 配置说明

修改 `module-metadata-service/src/main/resources/application.yml`：

```yaml
server:
  port: 8080              # 服务端口

spring:
  datasource:
    url: jdbc:mysql://your-host:3306/your-db?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai
    username: your-username
    password: your-password

logging:
  level:
    root: info            # 日志级别
```

## 使用示例

### 1. 创建数据源

```bash
curl -X POST http://localhost:8080/api/datasources \
  -H "Content-Type: application/json" \
  -d '{
    "name": "生产数据库",
    "dbType": "MySQL",
    "jdbcUrl": "jdbc:mysql://prod-host:3306/prod_db",
    "username": "user",
    "password": "pass",
    "defaultFlag": false,
    "enabled": true
  }'
```

### 2. 采集元数据

```bash
curl -X POST http://localhost:8080/api/metadata-collections/execute \
  -H "Content-Type: application/json" \
  -d '{
    "datasourceId": "datasource-id",
    "schemaName": "schema-name"
  }'
```

### 3. 查询表结构

```bash
curl -X GET "http://localhost:8080/api/metadata/tables/user?datasourceId=datasource-id&schemaName=schema-name&include=columns,primaryKeys,foreignKeys,indexes"
```

### 4. 生成SQL

#### 生成建表SQL

```bash
curl -X POST http://localhost:8080/api/sql/create-table \
  -H "Content-Type: application/json" \
  -d '{
    "datasourceId": "datasource-id",
    "databaseType": "MySQL",
    "table": {
      "name": "user",
      "schemaName": "test",
      "columns": [
        {
          "name": "id",
          "typeName": "BIGINT",
          "nullable": false,
          "autoIncrement": true
        },
        {
          "name": "username",
          "typeName": "VARCHAR",
          "length": 50,
          "nullable": false
        }
      ],
      "primaryKey": {
        "columns": ["id"]
      }
    }
  }'
```

#### 生成查询SQL（带分页）

```bash
curl -X POST http://localhost:8080/api/sql/select \
  -H "Content-Type: application/json" \
  -d '{
    "datasourceId": "datasource-id",
    "databaseType": "MySQL",
    "tableName": "user",
    "schemaName": "test",
    "selectColumns": ["id", "username", "email"],
    "where": "status = 1",
    "orderBy": "id DESC",
    "pageNo": 1,
    "pageSize": 10
  }'
```

## 项目结构详解

### component-dbDialect（数据库方言组件）

提供不同数据库的方言实现，解决SQL语法差异。

**核心接口：**
- `MetaDialect` - 元数据查询接口
- `DDLDialect` - DDL语句生成接口
- `DMLDialect` - DML语句生成接口
- `DQLDialect` - DQL语句生成接口
- `DBServices` - 方言服务注册和查找

**支持的数据库：**
- MySQL 5.x / 8.x
- PostgreSQL 9.x+
- Oracle 8i / 10g / 11g+
- SQL Server 2000 / 2005+
- SQLite 3.x
- DB2 9.x+
- Sybase ASE 15.x+
- Apache Hive
- Teradata 14.x+

### component-dbModel（数据模型组件）

定义统一的数据库元数据模型。

**核心模型类：**
- `Database` - 数据库模型
- `Schema` - Schema模型
- `Table` - 表模型
- `Column` - 字段模型
- `PrimaryKey` - 主键模型
- `ForeignKey` - 外键模型
- `Index` - 索引模型
- `DatabaseInfo` - 数据库信息

**常量定义：**
- `DatabaseType` - 数据库类型枚举
- `DatabaseDriver` - 数据库驱动常量
- `JdbcTypes` - JDBC类型映射
- `SqlTypes` - SQL类型映射

### module-metadata-api（API接口模块）

定义REST API接口契约。

**API接口：**
- `DatasourceApi` - 数据源管理API
- `MetadataApi` - 元数据查询API
- `MetadataCollectionApi` - 元数据采集API
- `SqlGeneratorApi` - SQL生成API

**DTO模型：**
- `DatasourceCreateRequest`
- `DatasourceUpdateRequest`
- `DatasourceResponse`
- `MetadataQueryRequest`
- `MetadataCollectionResponse`
- `CreateTableSqlRequest`
- `SelectSqlRequest`
- `InsertSqlRequest`
- `UpdateSqlRequest`
- `DeleteSqlRequest`

### module-metadata-service（服务实现模块）

实现核心业务逻辑。

**服务层：**
- `DatasourceService` - 数据源管理服务
- `MetadataService` - 元数据查询服务
- `MetadataCollectionService` - 元数据采集服务
- `SqlGeneratorService` - SQL生成服务

**核心组件：**
- `LiveMetadataExplorer` - 实时元数据探索器
- `MetadataSnapshotStore` - 元数据快照存储
- `ManagedDatasource` - 托管数据源

**控制器：**
- `DatasourceController` - 数据源管理控制器
- `MetadataController` - 元数据查询控制器
- `MetadataCollectionController` - 元数据采集控制器
- `SqlGeneratorController` - SQL生成控制器

## 数据库设计

### mm_datasource（数据源表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | VARCHAR(32) | 数据源ID（主键）|
| name | VARCHAR(100) | 数据源名称 |
| db_type | VARCHAR(50) | 数据库类型 |
| jdbc_url | VARCHAR(500) | JDBC连接URL |
| username | VARCHAR(100) | 用户名 |
| password | VARCHAR(200) | 密码 |
| driver_class_name | VARCHAR(200) | 驱动类名 |
| default_flag | TINYINT(1) | 是否默认数据源 |
| enabled | TINYINT(1) | 是否启用 |
| system_preset | TINYINT(1) | 是否系统预设 |

### mm_metadata_collection（元数据采集记录表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | VARCHAR(32) | 采集记录ID（主键）|
| datasource_id | VARCHAR(32) | 数据源ID |
| datasource_name | VARCHAR(100) | 数据源名称 |
| db_type | VARCHAR(50) | 数据库类型 |
| schema_name | VARCHAR(100) | Schema名称 |
| status | VARCHAR(20) | 采集状态 |
| table_count | INT | 表数量 |
| message | TEXT | 消息 |
| collected_at | DATETIME | 采集时间 |

### mm_table_snapshot（表元数据快照表）

存储采集到的表结构快照数据（JSON格式）。

## 扩展开发

### 添加新数据库支持

1. 在 `component-dbDialect` 模块创建新的方言实现类
2. 实现 `MetaDialect`、`DDLDialect`、`DMLDialect`、`DQLDialect` 接口
3. 使用 `@ProductAnnotation` 注解标记数据库类型
4. 在 `DatabaseType` 枚举中添加新数据库类型
5. 在 `DBServices` 中注册新方言

### 添加新的元数据类型

1. 在 `component-dbModel` 模块定义新的模型类
2. 扩展 `Table` 或 `Schema` 模型
3. 在 `MetaDialect` 接口中添加查询方法
4. 在各数据库方言中实现查询逻辑

## 常见问题

### Q: 如何添加对PostgreSQL的支持？

A: 项目已内置PostgreSQL支持，只需在创建数据源时选择PostgreSQL类型，并确保引入PostgreSQL JDBC驱动依赖。

### Q: 元数据采集失败怎么办？

A: 检查以下几点：
1. 数据源连接配置是否正确
2. 数据库用户是否有足够权限
3. 数据库服务是否正常运行
4. 查看日志获取详细错误信息

### Q: 如何配置数据源密码加密？

A: 当前版本使用明文存储密码，建议后续集成加密组件或使用密钥管理服务。

### Q: 支持定时采集元数据吗？

A: 当前版本仅支持手动触发采集，可结合Spring Task或Quartz实现定时采集。

## 部署说明

### 生产环境部署

项目已部署到腾讯云轻量应用服务器，提供以下访问方式：

**服务器信息**
- 服务器IP: 139.199.1.227
- 实例ID: lhins-8tlp8ujp
- 地域: ap-guangzhou
- 系统: OpenCloudOS 8.8

**部署配置**
- 运行环境: Java 17 OpenJDK
- 监听端口: 8081
- 部署路径: /root/target_20260320170839
- JAR 包: module-mcp-server-0.0.1-SNAPSHOT.jar (66MB)

**数据库配置**
- 数据库: metadata_manage (本地 MySQL)
- 用户: meta_user
- 连接: localhost:3306

**访问地址**
- 主页: http://139.199.1.227:8081
- API 接口: http://139.199.1.227:8081/api/datasources
- MCP 端点: http://139.199.1.227:8081/mcp

**MCP 工具列表**
项目提供了完整的 MCP 工具集，支持 AI 直接调用：

数据源管理工具：
- add_datasource - 添加新的数据库连接数据源
- list_datasources - 获取所有已配置的数据源列表
- get_datasource - 根据数据源名称获取详细信息
- update_datasource - 更新已存在的数据源配置
- delete_datasource - 删除指定的数据源
- test_datasource_connection - 测试数据源连接是否成功

元数据查询工具：
- get_database_metadata - 获取指定数据源的完整数据库元数据
- list_schemas - 获取数据源中的所有Schema/数据库列表
- list_tables - 获取指定Schema下的所有表列表
- get_table_metadata - 获取指定表的完整元数据
- list_table_columns - 获取指定表的所有字段信息
- get_primary_key - 获取指定表的主键信息
- list_foreign_keys - 获取指定表的所有外键信息
- list_indexes - 获取指定表的所有索引信息
- search_tables - 根据关键词搜索表名

元数据采集工具：
- collect_metadata - 采集指定数据源的元数据并保存为快照
- list_collections - 查看所有元数据采集历史记录
- list_source_schemas - 查看指定数据源的所有 Schema/数据库列表

SQL 生成工具：
- generate_select_sql - 生成查询 SQL 语句
- generate_insert_sql - 生成插入 SQL 语句
- generate_update_sql - 生成更新 SQL 语句
- generate_delete_sql - 生成删除 SQL 语句
- generate_create_table_sql - 生成创建表 SQL 语句

**管理命令**
```bash
# 查看应用日志
tail -f /root/target_20260320170839/app.log

# 停止应用
pkill -f 'module-mcp-server-0.0.1-SNAPSHOT.jar'

# 重启应用
cd /root/target_20260320170839
nohup /usr/lib/jvm/java-17-openjdk-17.0.17.0.10-1.oc8.x86_64/bin/java \
  -Dspring.profiles.active=local-mysql \
  -Ddatasource.url='jdbc:mysql://localhost:3306/metadata_manage?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true' \
  -Ddatasource.username=meta_user \
  -Ddatasource.password=MetaUser@2026 \
  -jar module-mcp-server-0.0.1-SNAPSHOT.jar > app.log 2>&1 &

# 检查应用状态
ps aux | grep 'module-mcp-server' | grep -v grep
netstat -tlnp | grep 8081
```

**重新部署步骤**
```bash
# 1. 本地构建项目
mvn clean package -DskipTests

# 2. 上传新的 JAR 包到服务器
scp module-mcp-server/target/module-mcp-server-0.0.1-SNAPSHOT.jar \
  root@139.199.1.227:/root/target_20260320170839/

# 3. 停止旧的应用
ssh root@139.199.1.227 "pkill -f 'module-mcp-server-0.0.1-SNAPSHOT.jar'"

# 4. 启动新的应用
ssh root@139.199.1.227 << 'EOF'
cd /root/target_20260320170839
nohup /usr/lib/jvm/java-17-openjdk-17.0.17.0.10-1.oc8.x86_64/bin/java \
  -Dspring.profiles.active=local-mysql \
  -Ddatasource.url='jdbc:mysql://localhost:3306/metadata_manage?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true' \
  -Ddatasource.username=meta_user \
  -Ddatasource.password=MetaUser@2026 \
  -jar module-mcp-server-0.0.1-SNAPSHOT.jar > app.log 2>&1 &
EOF

# 5. 验证部署
curl http://139.199.1.227:8081/api/datasources
```

## 贡献指南

欢迎贡献代码、提出建议或报告问题。

## 许可证

[TODO: 添加许可证信息]

## 联系方式

- 项目地址：[TODO: 添加项目地址]
- 问题反馈：[TODO: 添加反馈方式]
