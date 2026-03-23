package com.hxf.mcp.tool;

import java.util.List;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import com.hxf.api.dto.metadata.MetadataCollectRequest;
import com.hxf.api.dto.metadata.MetadataCollectionResponse;
import com.hxf.api.dto.metadata.MetadataQueryRequest;
import com.hxf.lib.db.metamodel.Column;
import com.hxf.lib.db.metamodel.Database;
import com.hxf.lib.db.metamodel.ForeignKey;
import com.hxf.lib.db.metamodel.Index;
import com.hxf.lib.db.metamodel.PrimaryKey;
import com.hxf.lib.db.metamodel.Schema;
import com.hxf.lib.db.metamodel.Table;
import com.hxf.service.MetadataService;
import com.hxf.service.metadata.MetadataSnapshotStore;
import com.hxf.service.metadata.MetadataCollectionService;

import lombok.extern.slf4j.Slf4j;

/**
 * 元数据抽取 MCP Tools
 * 封装元数据查询的核心功能供AI调用
 */
@Slf4j
@Component
public class MetadataTools {

    private final MetadataService metadataService;
    private final MetadataSnapshotStore metadataSnapshotStore;
    private final DatasourceTools datasourceTools;
    private final MetadataCollectionService metadataCollectionService;

    public MetadataTools(MetadataService metadataService,
                         MetadataSnapshotStore metadataSnapshotStore,
                         DatasourceTools datasourceTools,
                         MetadataCollectionService metadataCollectionService) {
        this.metadataService = metadataService;
        this.metadataSnapshotStore = metadataSnapshotStore;
        this.datasourceTools = datasourceTools;
        this.metadataCollectionService = metadataCollectionService;
    }

    /**
     * 获取数据库完整元数据
     */
    @Tool(name = "get_database_metadata", description = "获取指定数据源的完整数据库元数据，包括所有Schema、表、字段、主键、外键、索引等信息")
    public Database getDatabaseMetadata(
            @ToolParam(description = "数据源名称（或ID），如: MySQL测试库") String datasourceName,
            @ToolParam(description = "Schema名称，可选") String schemaName
    ) {
        String datasourceId = datasourceTools.resolveDatasourceId(datasourceName);
        log.info("MCP: Getting database metadata for datasource: {}, schema: {}", datasourceName, schemaName);
        MetadataQueryRequest request = new MetadataQueryRequest();
        request.setDatasourceId(datasourceId);
        request.setSchemaName(schemaName);
        return metadataService.getMetadata(request);
    }

    /**
     * 获取Schema列表
     */
    @Tool(name = "list_schemas", description = "获取数据源中的所有Schema/数据库列表")
    public List<Schema> listSchemas(
            @ToolParam(description = "数据源名称（或ID）") String datasourceName
    ) {
        String datasourceId = datasourceTools.resolveDatasourceId(datasourceName);
        log.info("MCP: Listing schemas for datasource: {}", datasourceName);
        return metadataService.getSchemas(datasourceId);
    }

    /**
     * 获取表列表
     */
    @Tool(name = "list_tables", description = "获取指定Schema下的所有表列表")
    public List<Table> listTables(
            @ToolParam(description = "数据源名称（或ID）") String datasourceName,
            @ToolParam(description = "Schema名称，可选") String schemaName
    ) {
        String datasourceId = datasourceTools.resolveDatasourceId(datasourceName);
        log.info("MCP: Listing tables for datasource: {}, schema: {}", datasourceName, schemaName);
        MetadataQueryRequest request = new MetadataQueryRequest();
        request.setDatasourceId(datasourceId);
        request.setSchemaName(schemaName);
        return metadataService.getTables(request);
    }

    /**
     * 获取表详情
     */
    @Tool(name = "get_table_metadata", description = "获取指定表的完整元数据，包括字段、主键、外键、索引等详细信息")
    public Table getTableMetadata(
            @ToolParam(description = "数据源名称（或ID）") String datasourceName,
            @ToolParam(description = "Schema名称，可选") String schemaName,
            @ToolParam(description = "表名") String tableName,
            @ToolParam(description = "是否包含字段信息", required = false) Boolean includeColumns,
            @ToolParam(description = "是否包含主键信息", required = false) Boolean includePrimaryKeys,
            @ToolParam(description = "是否包含外键信息", required = false) Boolean includeForeignKeys,
            @ToolParam(description = "是否包含索引信息", required = false) Boolean includeIndexes
    ) {
        String datasourceId = datasourceTools.resolveDatasourceId(datasourceName);
        log.info("MCP: Getting table metadata for datasource: {}, schema: {}, table: {}",
                datasourceName, schemaName, tableName);

        StringBuilder include = new StringBuilder();
        if (Boolean.TRUE.equals(includeColumns)) include.append("columns,");
        if (Boolean.TRUE.equals(includePrimaryKeys)) include.append("primaryKeys,");
        if (Boolean.TRUE.equals(includeForeignKeys)) include.append("foreignKeys,");
        if (Boolean.TRUE.equals(includeIndexes)) include.append("indexes,");

        String includeStr = include.length() > 0 ? include.toString() : null;
        return metadataService.getTable(datasourceId, schemaName, tableName, includeStr);
    }

    /**
     * 获取表字段列表
     */
    @Tool(name = "list_table_columns", description = "获取指定表的所有字段信息")
    public List<Column> listTableColumns(
            @ToolParam(description = "数据源名称（或ID）") String datasourceName,
            @ToolParam(description = "Schema名称，可选") String schemaName,
            @ToolParam(description = "表名") String tableName
    ) {
        String datasourceId = datasourceTools.resolveDatasourceId(datasourceName);
        log.info("MCP: Listing columns for datasource: {}, schema: {}, table: {}",
                datasourceName, schemaName, tableName);
        return metadataService.getColumns(datasourceId, schemaName, tableName);
    }

    /**
     * 获取表主键信息
     */
    @Tool(name = "get_primary_key", description = "获取指定表的主键信息")
    public PrimaryKey getPrimaryKey(
            @ToolParam(description = "数据源名称（或ID）") String datasourceName,
            @ToolParam(description = "Schema名称，可选") String schemaName,
            @ToolParam(description = "表名") String tableName
    ) {
        String datasourceId = datasourceTools.resolveDatasourceId(datasourceName);
        log.info("MCP: Getting primary key for datasource: {}, schema: {}, table: {}",
                datasourceName, schemaName, tableName);
        return metadataService.getPrimaryKey(datasourceId, schemaName, tableName);
    }

    /**
     * 获取表外键信息
     */
    @Tool(name = "list_foreign_keys", description = "获取指定表的所有外键信息")
    public List<ForeignKey> listForeignKeys(
            @ToolParam(description = "数据源名称（或ID）") String datasourceName,
            @ToolParam(description = "Schema名称，可选") String schemaName,
            @ToolParam(description = "表名") String tableName
    ) {
        String datasourceId = datasourceTools.resolveDatasourceId(datasourceName);
        log.info("MCP: Listing foreign keys for datasource: {}, schema: {}, table: {}",
                datasourceName, schemaName, tableName);
        return metadataService.getForeignKeys(datasourceId, schemaName, tableName);
    }

    /**
     * 获取表索引信息
     */
    @Tool(name = "list_indexes", description = "获取指定表的所有索引信息")
    public List<Index> listIndexes(
            @ToolParam(description = "数据源名称（或ID）") String datasourceName,
            @ToolParam(description = "Schema名称，可选") String schemaName,
            @ToolParam(description = "表名") String tableName
    ) {
        String datasourceId = datasourceTools.resolveDatasourceId(datasourceName);
        log.info("MCP: Listing indexes for datasource: {}, schema: {}, table: {}",
                datasourceName, schemaName, tableName);
        return metadataService.getIndexes(datasourceId, schemaName, tableName);
    }

    /**
     * 搜索表
     */
    @Tool(name = "search_tables", description = "根据关键词搜索表名")
    public List<Table> searchTables(
            @ToolParam(description = "数据源名称（或ID）") String datasourceName,
            @ToolParam(description = "Schema名称，可选") String schemaName,
            @ToolParam(description = "搜索关键词") String keyword
    ) {
        String datasourceId = datasourceTools.resolveDatasourceId(datasourceName);
        log.info("MCP: Searching tables for datasource: {}, schema: {}, keyword: {}",
                datasourceName, schemaName, keyword);

        MetadataQueryRequest request = new MetadataQueryRequest();
        request.setDatasourceId(datasourceId);
        request.setSchemaName(schemaName);
        List<Table> allTables = metadataService.getTables(request);

        if (keyword == null || keyword.isBlank()) {
            return allTables;
        }

        String lowerKeyword = keyword.toLowerCase();
        return allTables.stream()
                .filter(t -> t.getName().toLowerCase().contains(lowerKeyword) ||
                        (t.getRemarks() != null && t.getRemarks().toLowerCase().contains(lowerKeyword)))
                .toList();
    }

    /**
     * 采集数据源元数据到快照
     */
    @Tool(name = "collect_metadata", description = "采集指定数据源的元数据并保存为快照。采集内容包括所有Schema、表、字段、主键、外键、索引等信息")
    public MetadataCollectionResponse collectMetadata(
            @ToolParam(description = "数据源名称（或ID），如: MySQL测试库") String datasourceName,
            @ToolParam(description = "Schema名称，可选，不指定则采集整个数据库", required = false) String schemaName
    ) {
        String datasourceId = datasourceTools.resolveDatasourceId(datasourceName);
        log.info("MCP: Collecting metadata for datasource: {}, schema: {}", datasourceName, schemaName);
        MetadataCollectRequest request = new MetadataCollectRequest();
        request.setDatasourceId(datasourceId);
        request.setSchemaName(schemaName);
        return metadataCollectionService.collect(request);
    }

    /**
     * 查看元数据采集历史列表
     */
    @Tool(name = "list_collections", description = "查看所有元数据采集历史记录，包括采集时间、数据源、表数量等信息")
    public List<MetadataCollectionResponse> listCollections() {
        log.info("MCP: Listing metadata collections");
        return metadataCollectionService.listCollections();
    }

    /**
     * 查看数据源的 Schema 列表
     */
    @Tool(name = "list_source_schemas", description = "查看指定数据源的所有 Schema/数据库列表，用于采集前选择要采集的 Schema")
    public List<Schema> listSourceSchemas(
            @ToolParam(description = "数据源名称（或ID）") String datasourceName
    ) {
        String datasourceId = datasourceTools.resolveDatasourceId(datasourceName);
        log.info("MCP: Listing source schemas for datasource: {}", datasourceName);
        return metadataCollectionService.listSourceSchemas(datasourceId);
    }
}
