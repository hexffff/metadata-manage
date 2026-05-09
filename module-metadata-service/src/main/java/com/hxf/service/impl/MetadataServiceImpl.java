package com.hxf.service.impl;

import com.hxf.api.dto.metadata.MetadataMode;
import com.hxf.api.dto.metadata.MetadataQueryRequest;
import com.hxf.api.dto.sql.BaseSqlRequest;
import com.hxf.api.dto.sql.CreateTableSqlRequest;
import com.hxf.api.dto.sql.DeleteSqlRequest;
import com.hxf.api.dto.sql.InsertSqlRequest;
import com.hxf.api.dto.sql.SelectSqlRequest;
import com.hxf.api.dto.sql.UpdateSqlRequest;
import com.hxf.lib.db.constants.DatabaseType;
import com.hxf.lib.db.dialect.DDLDialect;
import com.hxf.lib.db.dialect.DBServices;
import com.hxf.lib.db.dialect.DMLDialect;
import com.hxf.lib.db.dialect.DQLDialect;
import com.hxf.lib.db.metamodel.Column;
import com.hxf.lib.db.metamodel.Database;
import com.hxf.lib.db.metamodel.ForeignKey;
import com.hxf.lib.db.metamodel.Index;
import com.hxf.lib.db.metamodel.PrimaryKey;
import com.hxf.lib.db.metamodel.Schema;
import com.hxf.lib.db.metamodel.Table;
import com.hxf.service.MetadataService;
import com.hxf.service.datasource.DatasourceService;
import com.hxf.service.exception.BadRequestException;
import com.hxf.service.exception.ErrorCodes;
import com.hxf.service.exception.ServiceException;
import com.hxf.service.metadata.LiveMetadataExplorer;
import com.hxf.service.metadata.MetadataSnapshotStore;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 元数据查询服务实现。
 * <p>
 * 根据 {@link MetadataMode} 路由到不同的数据源：
 * <ul>
 *   <li>{@code SNAPSHOT}（默认）：从 {@link MetadataSnapshotStore} 查询已采集的快照数据</li>
 *   <li>{@code LIVE}：从 {@link LiveMetadataExplorer} 实时查询数据源</li>
 * </ul>
 */
@Service
public class MetadataServiceImpl implements MetadataService {

    private final DatasourceService datasourceService;
    private final MetadataSnapshotStore metadataSnapshotStore;
    private final LiveMetadataExplorer liveMetadataExplorer;

    public MetadataServiceImpl(DatasourceService datasourceService,
                              MetadataSnapshotStore metadataSnapshotStore,
                              LiveMetadataExplorer liveMetadataExplorer) {
        this.datasourceService = datasourceService;
        this.metadataSnapshotStore = metadataSnapshotStore;
        this.liveMetadataExplorer = liveMetadataExplorer;
    }

    @Override
    public Database getMetadata(MetadataQueryRequest request) {
        MetadataMode mode = request == null ? MetadataMode.SNAPSHOT : request.getMode();
        if (mode == MetadataMode.LIVE) {
            return liveMetadataExplorer.getMetadata(request);
        }
        return metadataSnapshotStore.getMetadata(request);
    }

    @Override
    public List<Schema> getSchemas(String datasourceId, MetadataMode mode) {
        MetadataMode safeMode = mode == null ? MetadataMode.SNAPSHOT : mode;
        if (safeMode == MetadataMode.LIVE) {
            return liveMetadataExplorer.getSchemas(datasourceId);
        }
        return metadataSnapshotStore.getSchemas(datasourceId);
    }

    @Override
    public List<Table> getTables(MetadataQueryRequest request) {
        MetadataMode mode = request == null ? MetadataMode.SNAPSHOT : request.getMode();
        if (mode == MetadataMode.LIVE) {
            return liveMetadataExplorer.getTables(request);
        }
        return metadataSnapshotStore.getTables(request);
    }

    @Override
    public Table getTable(String datasourceId, String schemaName, String tableName, String include, MetadataMode mode) {
        if (!StringUtils.hasText(tableName)) {
            throw new BadRequestException("表名不能为空");
        }
        MetadataMode safeMode = mode == null ? MetadataMode.SNAPSHOT : mode;
        if (safeMode == MetadataMode.LIVE) {
            return liveMetadataExplorer.getTable(datasourceId, schemaName, tableName, include);
        }
        return metadataSnapshotStore.getTable(datasourceId, schemaName, tableName, include);
    }

    @Override
    public List<Column> getColumns(String datasourceId, String schemaName, String tableName, MetadataMode mode) {
        Table table = getTable(datasourceId, schemaName, tableName, "columns", mode);
        return table.getColumns() == null ? new ArrayList<>() : table.getColumns();
    }

    @Override
    public PrimaryKey getPrimaryKey(String datasourceId, String schemaName, String tableName, MetadataMode mode) {
        Table table = getTable(datasourceId, schemaName, tableName, "primaryKeys", mode);
        return table.getPrimaryKey();
    }

    @Override
    public List<ForeignKey> getForeignKeys(String datasourceId, String schemaName, String tableName, MetadataMode mode) {
        Table table = getTable(datasourceId, schemaName, tableName, "foreignKeys", mode);
        return table.getForeignKeys() == null ? new ArrayList<>() : new ArrayList<>(table.getForeignKeys());
    }

    @Override
    public List<Index> getIndexes(String datasourceId, String schemaName, String tableName, MetadataMode mode) {
        Table table = getTable(datasourceId, schemaName, tableName, "indexes", mode);
        return table.getIndices() == null ? new ArrayList<>() : new ArrayList<>(table.getIndices());
    }

    // ========== SQL 生成方法（不需要 mode 参数） ==========

    @Override
    public String generateCreateTableSql(CreateTableSqlRequest request) {
        CreateTableSqlRequest safeRequest = requireSqlRequest(request, "建表SQL");
        Table table = requireTable(safeRequest.getTable());
        DDLDialect ddlDialect = lookupDialect(resolveDatabaseType(safeRequest), DDLDialect.class);
        try {
            return ddlDialect.createTableSQL(table);
        } catch (RuntimeException ex) {
            throw new ServiceException(ErrorCodes.SQL_GENERATE_FAILED, "生成建表SQL失败", ex);
        }
    }

    @Override
    public String generateInsertSql(InsertSqlRequest request) {
        InsertSqlRequest safeRequest = requireSqlRequest(request, "插入SQL");
        Table table = requireTable(safeRequest.getTable());
        DMLDialect dmlDialect = lookupDialect(resolveDatabaseType(safeRequest), DMLDialect.class);
        List<Column> columns = resolveColumns(table, safeRequest.getColumnNames());
        try {
            if (StringUtils.hasText(safeRequest.getBatchSelectSql())) {
                return dmlDialect.buildBatchInsertSQL(table, columns, safeRequest.getBatchSelectSql());
            }
            return dmlDialect.buildInsertSQL(table, columns);
        } catch (RuntimeException ex) {
            throw new ServiceException(ErrorCodes.SQL_GENERATE_FAILED, "生成插入SQL失败", ex);
        }
    }

    @Override
    public String generateSelectSql(SelectSqlRequest request) {
        if (request == null || !StringUtils.hasText(request.getTableName())) {
            throw new BadRequestException("查询SQL必须提供tableName");
        }
        String baseSql = buildSelectSql(request);
        if (request.getPageNo() != null || request.getPageSize() != null) {
            if (request.getPageNo() == null || request.getPageNo() < 1 || request.getPageSize() == null || request.getPageSize() < 1) {
                throw new BadRequestException("分页参数pageNo和pageSize必须同时大于0");
            }
            DQLDialect dqlDialect = lookupDialect(resolveDatabaseType(request), DQLDialect.class);
            long offset = ((long) request.getPageNo() - 1L) * request.getPageSize() + 1L;
            return dqlDialect.buildPageSQL(baseSql, offset, request.getPageSize());
        }
        return baseSql;
    }

    @Override
    public String generateUpdateSql(UpdateSqlRequest request) {
        UpdateSqlRequest safeRequest = requireSqlRequest(request, "更新SQL");
        Table table = requireTable(safeRequest.getTable());
        DMLDialect dmlDialect = lookupDialect(resolveDatabaseType(safeRequest), DMLDialect.class);
        List<Column> columns = resolveColumnsForUpdate(table, safeRequest.getColumnNames());
        try {
            return dmlDialect.buildUpdateSQL(table, columns, normalizeWhere(safeRequest.getWhere()));
        } catch (RuntimeException ex) {
            throw new ServiceException(ErrorCodes.SQL_GENERATE_FAILED, "生成更新SQL失败", ex);
        }
    }

    @Override
    public String generateDeleteSql(DeleteSqlRequest request) {
        DeleteSqlRequest safeRequest = requireSqlRequest(request, "删除SQL");
        Table table = requireTableName(safeRequest.getTable());
        DMLDialect dmlDialect = lookupDialect(resolveDatabaseType(safeRequest), DMLDialect.class);
        List<Column> columns = resolveColumns(table, safeRequest.getColumnNames(), false);
        String where = safeRequest.getWhere();
        try {
            if (!columns.isEmpty() && StringUtils.hasText(where)) {
                return buildDeleteWithColumnsAndWhere(table, columns, where);
            }
            if (!columns.isEmpty()) {
                return dmlDialect.buildDeleteSQL(table, columns);
            }
            if (StringUtils.hasText(where)) {
                return dmlDialect.buildDeleteSQL(table, normalizeWhere(where));
            }
            return dmlDialect.buildDeleteSQL(table);
        } catch (RuntimeException ex) {
            throw new ServiceException(ErrorCodes.SQL_GENERATE_FAILED, "生成删除SQL失败", ex);
        }
    }

    // ========== 私有辅助方法 ==========

    private <T> T lookupDialect(DatabaseType databaseType, Class<T> dialectClass) {
        if (databaseType == null || DatabaseType.Unknown.equals(databaseType)) {
            throw new ServiceException(ErrorCodes.UNSUPPORTED_DATABASE_TYPE, "无法识别数据库类型");
        }
        try {
            T dialect = DBServices.instance().lookup(databaseType, dialectClass);
            if (dialect == null) {
                throw new ServiceException(ErrorCodes.DIALECT_NOT_FOUND, "未找到方言实现: " + dialectClass.getSimpleName());
            }
            return dialect;
        } catch (ServiceException ex) {
            throw ex;
        } catch (Throwable ex) {
            throw new ServiceException(ErrorCodes.DIALECT_NOT_FOUND,
                    "加载方言失败: " + databaseType.name() + " / " + dialectClass.getSimpleName(), ex);
        }
    }

    private DatabaseType resolveDatabaseType(BaseSqlRequest request) {
        if (request == null) {
            throw new BadRequestException("SQL生成请求不能为空");
        }
        DatabaseType databaseType = datasourceService.resolveDatabaseType(request.getDatasourceId(), request.getDatabaseType());
        if (DatabaseType.Unknown.equals(databaseType)) {
            throw new ServiceException(ErrorCodes.UNSUPPORTED_DATABASE_TYPE, "不支持的数据库类型");
        }
        return databaseType;
    }

    private <T extends BaseSqlRequest> T requireSqlRequest(T request, String actionName) {
        if (request == null) {
            throw new BadRequestException(actionName + "请求不能为空");
        }
        return request;
    }

    private Table requireTable(Table table) {
        Table validTable = requireTableName(table);
        if (validTable.getColumns() == null || validTable.getColumns().isEmpty()) {
            throw new BadRequestException("表结构必须至少包含一个字段");
        }
        return validTable;
    }

    private Table requireTableName(Table table) {
        if (table == null || !StringUtils.hasText(table.getName())) {
            throw new BadRequestException("表结构不能为空，且必须包含表名");
        }
        return table;
    }

    private List<Column> resolveColumns(Table table, List<String> columnNames) {
        return resolveColumns(table, columnNames, true);
    }

    private List<Column> resolveColumns(Table table, List<String> columnNames, boolean useAllWhenEmpty) {
        List<Column> resolvedColumns = new ArrayList<>();
        if (columnNames == null || columnNames.isEmpty()) {
            if (useAllWhenEmpty) {
                resolvedColumns.addAll(table.getColumns());
            }
            return resolvedColumns;
        }
        for (String columnName : columnNames) {
            Column column = table.getColumn(columnName);
            if (column == null) {
                throw new BadRequestException("表中不存在字段: " + columnName);
            }
            resolvedColumns.add(column);
        }
        if (resolvedColumns.isEmpty() && useAllWhenEmpty) {
            throw new BadRequestException("未解析到可用字段");
        }
        return resolvedColumns;
    }

    private List<Column> resolveColumnsForUpdate(Table table, List<String> columnNames) {
        if (columnNames != null && !columnNames.isEmpty()) {
            return resolveColumns(table, columnNames);
        }
        List<Column> columns = new ArrayList<>(table.getNotPrimaryKeyColumns());
        if (columns.isEmpty()) {
            columns.addAll(table.getColumns());
        }
        if (columns.isEmpty()) {
            throw new BadRequestException("更新SQL缺少字段定义");
        }
        return columns;
    }

    private String normalizeWhere(String where) {
        if (!StringUtils.hasText(where)) {
            return "";
        }
        String normalized = where.trim();
        if (normalized.toUpperCase().startsWith("WHERE ")) {
            return " " + normalized;
        }
        return " WHERE " + normalized;
    }

    private String buildSelectSql(SelectSqlRequest request) {
        String columns = (request.getSelectColumns() == null || request.getSelectColumns().isEmpty())
                ? "*"
                : String.join(", ", request.getSelectColumns());
        String tableFullName = buildTableReference(request.getSchemaName(), request.getTableName()).getFullName();
        StringBuilder builder = new StringBuilder();
        builder.append("SELECT ").append(columns).append(" FROM ").append(tableFullName);
        if (StringUtils.hasText(request.getWhere())) {
            builder.append(" WHERE ").append(request.getWhere().trim());
        }
        if (StringUtils.hasText(request.getOrderBy())) {
            builder.append(" ORDER BY ").append(request.getOrderBy().trim());
        }
        return builder.toString();
    }

    private Table buildTableReference(String schemaName, String tableName) {
        Schema schema = StringUtils.hasText(schemaName) ? new Schema(null, schemaName) : null;
        return new Table(schema, tableName);
    }

    private String buildDeleteWithColumnsAndWhere(Table table, List<Column> columns, String where) {
        String whereClause = columns.stream()
                .map(column -> column.getName() + "=?")
                .collect(Collectors.joining(" AND "));
        String normalizedWhere = where.trim();
        if (normalizedWhere.toUpperCase().startsWith("WHERE ")) {
            normalizedWhere = normalizedWhere.substring(6).trim();
        }
        return "DELETE FROM " + table.getFullName() + " WHERE " + whereClause + " AND (" + normalizedWhere + ")";
    }
}
