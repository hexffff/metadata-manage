package com.hxf.mcp.tool;

import java.util.ArrayList;
import java.util.List;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import com.hxf.api.dto.sql.CreateTableSqlRequest;
import com.hxf.api.dto.sql.DeleteSqlRequest;
import com.hxf.api.dto.sql.InsertSqlRequest;
import com.hxf.api.dto.sql.SelectSqlRequest;
import com.hxf.api.dto.sql.UpdateSqlRequest;
import com.hxf.lib.db.metamodel.Table;
import com.hxf.service.MetadataService;
import com.hxf.service.datasource.DatasourceService;
import com.hxf.service.metadata.MetadataSnapshotStore;

import lombok.extern.slf4j.Slf4j;

/**
 * SQL生成 MCP Tools
 * 封装SQL生成的核心功能供AI调用
 */
@Slf4j
@Component
public class SqlGeneratorTools {

    private final MetadataService metadataService;
    private final DatasourceService datasourceService;
    private final MetadataSnapshotStore metadataSnapshotStore;
    private final DatasourceTools datasourceTools;

    public SqlGeneratorTools(MetadataService metadataService,
                             DatasourceService datasourceService,
                             MetadataSnapshotStore metadataSnapshotStore,
                             DatasourceTools datasourceTools) {
        this.metadataService = metadataService;
        this.datasourceService = datasourceService;
        this.metadataSnapshotStore = metadataSnapshotStore;
        this.datasourceTools = datasourceTools;
    }

    /**
     * 生成SELECT查询SQL
     */
    @Tool(name = "generate_select_sql", description = "生成SELECT查询SQL语句，支持指定列、条件、分页、排序")
    public String generateSelectSql(
            @ToolParam(description = "数据源名称（或ID），如: MySQL测试库") String datasourceName,
            @ToolParam(description = "表名") String tableName,
            @ToolParam(description = "Schema名称，可选") String schemaName,
            @ToolParam(description = "要查询的列名列表，用逗号分隔，如: id,name,age") String selectColumns,
            @ToolParam(description = "WHERE条件，如: age > 18 AND status = 'active'") String where,
            @ToolParam(description = "排序字段，如: created_at DESC") String orderBy,
            @ToolParam(description = "分页页码") Integer pageNo,
            @ToolParam(description = "每页数量") Integer pageSize
    ) {
        String datasourceId = datasourceTools.resolveDatasourceId(datasourceName);
        log.info("MCP: Generating SELECT SQL for datasource: {}, table: {}", datasourceName, tableName);

        SelectSqlRequest request = new SelectSqlRequest();
        request.setDatasourceId(datasourceId);
        request.setTableName(tableName);
        request.setSchemaName(schemaName);
        request.setSelectColumns(parseColumns(selectColumns));
        request.setWhere(where);
        request.setOrderBy(orderBy);
        request.setPageNo(pageNo);
        request.setPageSize(pageSize);

        return metadataService.generateSelectSql(request);
    }

    /**
     * 生成INSERT插入SQL
     */
    @Tool(name = "generate_insert_sql", description = "生成INSERT插入SQL语句")
    public String generateInsertSql(
            @ToolParam(description = "数据源名称（或ID）") String datasourceName,
            @ToolParam(description = "表名") String tableName,
            @ToolParam(description = "Schema名称，可选") String schemaName,
            @ToolParam(description = "要插入的列名列表，用逗号分隔") String columnNames
    ) {
        String datasourceId = datasourceTools.resolveDatasourceId(datasourceName);
        log.info("MCP: Generating INSERT SQL for datasource: {}, table: {}", datasourceName, tableName);

        // 从元数据获取表结构
        Table table = metadataSnapshotStore.getTable(datasourceId, schemaName, tableName);
        if (table == null) {
            return "Error: Table not found. Please collect metadata first.";
        }

        InsertSqlRequest request = new InsertSqlRequest();
        request.setDatasourceId(datasourceId);
        request.setTable(table);
        request.setColumnNames(parseColumns(columnNames));

        return metadataService.generateInsertSql(request);
    }

    /**
     * 生成UPDATE更新SQL
     */
    @Tool(name = "generate_update_sql", description = "生成UPDATE更新SQL语句")
    public String generateUpdateSql(
            @ToolParam(description = "数据源名称（或ID）") String datasourceName,
            @ToolParam(description = "表名") String tableName,
            @ToolParam(description = "Schema名称，可选") String schemaName,
            @ToolParam(description = "要更新的列名列表，用逗号分隔") String columnNames,
            @ToolParam(description = "WHERE条件，如: id = 1") String where
    ) {
        String datasourceId = datasourceTools.resolveDatasourceId(datasourceName);
        log.info("MCP: Generating UPDATE SQL for datasource: {}, table: {}", datasourceName, tableName);

        Table table = metadataSnapshotStore.getTable(datasourceId, schemaName, tableName);
        if (table == null) {
            return "Error: Table not found. Please collect metadata first.";
        }

        UpdateSqlRequest request = new UpdateSqlRequest();
        request.setDatasourceId(datasourceId);
        request.setTable(table);
        request.setColumnNames(parseColumns(columnNames));
        request.setWhere(where);

        return metadataService.generateUpdateSql(request);
    }

    /**
     * 生成DELETE删除SQL
     */
    @Tool(name = "generate_delete_sql", description = "生成DELETE删除SQL语句")
    public String generateDeleteSql(
            @ToolParam(description = "数据源名称（或ID）") String datasourceName,
            @ToolParam(description = "表名") String tableName,
            @ToolParam(description = "Schema名称，可选") String schemaName,
            @ToolParam(description = "WHERE条件，如: id = 1") String where
    ) {
        String datasourceId = datasourceTools.resolveDatasourceId(datasourceName);
        log.info("MCP: Generating DELETE SQL for datasource: {}, table: {}", datasourceName, tableName);

        Table table = metadataSnapshotStore.getTable(datasourceId, schemaName, tableName);
        if (table == null) {
            return "Error: Table not found. Please collect metadata first.";
        }

        DeleteSqlRequest request = new DeleteSqlRequest();
        request.setDatasourceId(datasourceId);
        request.setTable(table);
        request.setWhere(where);

        return metadataService.generateDeleteSql(request);
    }

    /**
     * 生成CREATE TABLE建表SQL
     */
    @Tool(name = "generate_create_table_sql", description = "根据表结构元数据生成CREATE TABLE建表SQL语句")
    public String generateCreateTableSql(
            @ToolParam(description = "数据源名称（或ID），用于确定数据库类型") String datasourceName,
            @ToolParam(description = "Schema名称，可选") String schemaName,
            @ToolParam(description = "表名") String tableName
    ) {
        String datasourceId = datasourceTools.resolveDatasourceId(datasourceName);
        log.info("MCP: Generating CREATE TABLE SQL for datasource: {}, table: {}", datasourceName, tableName);

        Table table = metadataSnapshotStore.getTable(datasourceId, schemaName, tableName);
        if (table == null) {
            return "Error: Table not found in metadata snapshot. Please collect metadata first.";
        }

        CreateTableSqlRequest request = new CreateTableSqlRequest();
        request.setDatasourceId(datasourceId);
        request.setTable(table);

        return metadataService.generateCreateTableSql(request);
    }

    /**
     * 辅助方法：解析逗号分隔的列名
     */
    private List<String> parseColumns(String columns) {
        if (columns == null || columns.isBlank()) {
            return null;
        }
        List<String> result = new ArrayList<>();
        for (String col : columns.split(",")) {
            String trimmed = col.trim();
            if (!trimmed.isEmpty()) {
                result.add(trimmed);
            }
        }
        return result.isEmpty() ? null : result;
    }
}
