package com.hxf.service.metadata;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hxf.api.dto.datasource.DatasourceResponse;
import com.hxf.api.dto.metadata.MetadataCollectionResponse;
import com.hxf.api.dto.metadata.MetadataQueryRequest;
import com.hxf.lib.db.metamodel.Column;
import com.hxf.lib.db.metamodel.ColumnDataType;
import com.hxf.lib.db.metamodel.Database;
import com.hxf.lib.db.metamodel.ForeignKey;
import com.hxf.lib.db.metamodel.Index;
import com.hxf.lib.db.metamodel.IndexColumn;
import com.hxf.lib.db.metamodel.PrimaryKey;
import com.hxf.lib.db.metamodel.Schema;
import com.hxf.lib.db.metamodel.Table;
import com.hxf.service.exception.ErrorCodes;
import com.hxf.service.exception.NotFoundException;
import com.hxf.service.exception.ServiceException;

@Component
public class MetadataSnapshotStore {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public MetadataSnapshotStore(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    public Database getMetadata(MetadataQueryRequest request) {
        Database database = new Database("metadata-manage");
        List<Schema> schemas = getSchemas(request == null ? null : request.getDatasourceId());
        List<Table> tables = getTables(request);
        database.addSchemas(schemas);
        database.addTables(tables);
        return database;
    }

    public List<Schema> getSchemas(String datasourceId) {
        String sql = "SELECT DISTINCT schema_name FROM mm_metadata_snapshot WHERE (? IS NULL OR datasource_id = ?) ORDER BY schema_name";
        return jdbcTemplate.query(sql, (rs, rowNum) -> buildSchema(rs.getString("schema_name")), datasourceId, datasourceId);
    }

    public List<Table> getTables(MetadataQueryRequest request) {
        MetadataQueryRequest safeRequest = request == null ? new MetadataQueryRequest() : request;
        StringBuilder sql = new StringBuilder("SELECT table_json FROM mm_metadata_snapshot WHERE 1=1");
        List<Object> args = new ArrayList<>();
        if (StringUtils.hasText(safeRequest.getDatasourceId())) {
            sql.append(" AND datasource_id = ?");
            args.add(safeRequest.getDatasourceId().trim());
        }
        if (StringUtils.hasText(safeRequest.getSchemaName())) {
            sql.append(" AND schema_name = ?");
            args.add(safeRequest.getSchemaName().trim());
        }
        if (StringUtils.hasText(safeRequest.getKeyword())) {
            sql.append(" AND (LOWER(table_name) LIKE ? OR LOWER(COALESCE(table_remark, '')) LIKE ?)");
            String keyword = "%" + safeRequest.getKeyword().trim().toLowerCase() + "%";
            args.add(keyword);
            args.add(keyword);
        }
        sql.append(" ORDER BY schema_name, table_name");
        return jdbcTemplate.query(sql.toString(), (rs, rowNum) -> deserializeTable(rs.getString("table_json")), args.toArray());
    }

    public Table getTable(String datasourceId, String schemaName, String tableName) {
        return getTable(datasourceId, schemaName, tableName, null);
    }

    /**
     * 获取指定表详情。
     *
     * @param include 包含的元数据详情（columns, primaryKeys 等），{@code null} 或空时返回完整信息
     */
    public Table getTable(String datasourceId, String schemaName, String tableName, String include) {
        String normalizedSchemaName = normalizeSchemaName(schemaName);
        List<Table> tables = jdbcTemplate.query(
                "SELECT table_json FROM mm_metadata_snapshot WHERE datasource_id = ? AND schema_name = ? AND table_name = ? LIMIT 1",
                (rs, rowNum) -> deserializeTable(rs.getString("table_json")),
                datasourceId,
                normalizedSchemaName,
                tableName
        );
        if (tables.isEmpty()) {
            throw new NotFoundException(ErrorCodes.METADATA_QUERY_FAILED, "未找到已采集的元数据: " + tableName);
        }
        Table table = tables.get(0);
        // 快照模式：table_json 已存储完整信息，include 参数用于兼容接口，实际返回完整 Table
        // 调用方通过 Table.getColumns() 等方法获取所需部分
        return table;
    }

    public List<MetadataCollectionResponse> listCollections() {
        return jdbcTemplate.query(
                "SELECT id, datasource_id, datasource_name, db_type, schema_name, status, table_count, message, collected_at FROM mm_metadata_collection ORDER BY collected_at DESC, id DESC",
                this::mapCollection
        );
    }

    @Transactional
    public void replaceSnapshots(DatasourceResponse datasource, String schemaName, List<Table> tables, LocalDateTime collectedAt) {
        String normalizedSchemaName = normalizeSchemaName(schemaName);
        if (StringUtils.hasText(normalizedSchemaName)) {
            jdbcTemplate.update("DELETE FROM mm_metadata_snapshot WHERE datasource_id = ? AND schema_name = ?",
                    datasource.getId(), normalizedSchemaName);
        } else {
            jdbcTemplate.update("DELETE FROM mm_metadata_snapshot WHERE datasource_id = ?", datasource.getId());
        }
        for (Table table : tables) {
            jdbcTemplate.update(
                    "INSERT INTO mm_metadata_snapshot (id, datasource_id, datasource_name, db_type, schema_name, table_name, table_remark, column_count, primary_key_count, foreign_key_count, table_json, collected_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    UUID.randomUUID().toString().replace("-", ""),
                    datasource.getId(),
                    datasource.getName(),
                    datasource.getDbType(),
                    normalizeSchemaName(tableSchemaName(table)),
                    table.getName(),
                    table.getTableRemark(),
                    table.getColumns() == null ? 0 : table.getColumns().size(),
                    table.getPrimaryKey() == null ? 0 : table.getPrimaryKey().getColumns().size(),
                    table.getForeignKeys() == null ? 0 : table.getForeignKeys().size(),
                    serializeTable(table),
                    Timestamp.valueOf(collectedAt)
            );
        }
    }

    public void recordCollection(MetadataCollectionResponse response) {
        jdbcTemplate.update(
                "INSERT INTO mm_metadata_collection (id, datasource_id, datasource_name, db_type, schema_name, status, table_count, message, collected_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                response.getId(),
                response.getDatasourceId(),
                response.getDatasourceName(),
                response.getDbType(),
                normalizeSchemaName(response.getSchemaName()),
                response.getStatus(),
                response.getTableCount() == null ? 0 : response.getTableCount(),
                response.getMessage(),
                Timestamp.valueOf(response.getCollectedAt() == null ? LocalDateTime.now() : response.getCollectedAt())
        );
    }

    private MetadataCollectionResponse mapCollection(ResultSet rs, int rowNum) throws SQLException {
        MetadataCollectionResponse response = new MetadataCollectionResponse();
        response.setId(rs.getString("id"));
        response.setDatasourceId(rs.getString("datasource_id"));
        response.setDatasourceName(rs.getString("datasource_name"));
        response.setDbType(rs.getString("db_type"));
        response.setSchemaName(rs.getString("schema_name"));
        response.setStatus(rs.getString("status"));
        response.setTableCount(rs.getInt("table_count"));
        response.setMessage(rs.getString("message"));
        Timestamp collectedAt = rs.getTimestamp("collected_at");
        response.setCollectedAt(collectedAt == null ? null : collectedAt.toLocalDateTime());
        return response;
    }

    private String serializeTable(Table table) {
        try {
            return objectMapper.writeValueAsString(table);
        } catch (JsonProcessingException ex) {
            throw new ServiceException(ErrorCodes.METADATA_QUERY_FAILED, "元数据序列化失败", ex);
        }
    }

    private Table deserializeTable(String tableJson) {
        try {
            JsonNode root = objectMapper.readTree(tableJson);
            Schema schema = parseSchema(root.path("schema"));
            Table table = new Table(schema, text(root, "name"));
            table.setRemarks(text(root, "remarks"));
            table.setRemarkExt(text(root, "remarkExt"));
            table.setTableRemark(text(root, "tableRemark"));

            Map<String, Column> columnMap = new LinkedHashMap<>();
            for (JsonNode columnNode : iterable(root.path("columns"))) {
                Column column = parseColumn(table, columnNode);
                table.addColumn(column);
                columnMap.put(column.getName(), column);
            }

            JsonNode primaryKeyNode = root.path("primaryKey");
            if (primaryKeyNode.isObject() && !primaryKeyNode.isEmpty()) {
                PrimaryKey primaryKey = new PrimaryKey(table, text(primaryKeyNode, "name"));
                for (JsonNode indexColumnNode : iterable(primaryKeyNode.path("columns"))) {
                    Column column = resolveColumn(table, columnMap, text(indexColumnNode, "name"));
                    IndexColumn indexColumn = new IndexColumn(primaryKey, column);
                    indexColumn.setIndexOrdinalPosition(indexColumnNode.path("indexOrdinalPosition").asInt(0));
                    primaryKey.addColumn(indexColumn);
                    column.setPartOfPrimaryKey(true);
                }
                table.setPrimaryKey(primaryKey);
            }

            JsonNode indexNodes = root.path("indices");
            if (!indexNodes.isArray()) {
                indexNodes = root.path("indexes");
            }
            for (JsonNode indexNode : iterable(indexNodes)) {
                Index index = new Index(table, text(indexNode, "name"));
                index.setUnique(bool(indexNode, "unique") || bool(indexNode, "isUnique"));
                index.setColumnsStr(text(indexNode, "columnsStr"));
                if (!StringUtils.hasText(index.getColumnsStr())) {
                    for (JsonNode indexColumnNode : iterable(indexNode.path("columns"))) {
                        Column column = resolveColumn(table, columnMap, text(indexColumnNode, "name"));
                        IndexColumn indexColumn = new IndexColumn(index, column);
                        indexColumn.setIndexOrdinalPosition(indexColumnNode.path("indexOrdinalPosition").asInt(0));
                        index.addColumn(indexColumn);
                    }
                }
                table.addIndex(index);
            }

            for (JsonNode foreignKeyNode : iterable(root.path("foreignKeys"))) {
                ForeignKey foreignKey = new ForeignKey(table, text(foreignKeyNode, "name"));
                foreignKey.setForeignKeyColumn(text(foreignKeyNode, "foreignKeyColumn"));
                foreignKey.setPrimaryKeyColumn(text(foreignKeyNode, "primaryKeyColumn"));
                foreignKey.setReferenceSchema(text(foreignKeyNode, "referenceSchema"));
                foreignKey.setReferenceTable(text(foreignKeyNode, "referenceTable"));
                table.addForeignKey(foreignKey);
            }
            return table;
        } catch (Exception ex) {
            throw new ServiceException(ErrorCodes.METADATA_QUERY_FAILED, "元数据反序列化失败", ex);
        }
    }

    private Column parseColumn(Table table, JsonNode columnNode) {
        Column column = new Column(table, text(columnNode, "name"));
        column.setRemarks(text(columnNode, "remarks"));
        column.setRemarkExt(text(columnNode, "remarkExt"));
        column.setDefaultValue(text(columnNode, "defaultValue"));
        column.setNullable(bool(columnNode, "nullable"));
        column.setPartOfPrimaryKey(bool(columnNode, "partOfPrimaryKey") || bool(columnNode, "isPartOfPrimaryKey"));
        column.setPartOfUniqueIndex(bool(columnNode, "partOfUniqueIndex") || bool(columnNode, "isPartOfUniqueIndex"));
        column.setOrdinalPosition(columnNode.path("ordinalPosition").asInt(0));
        column.setPrecision(columnNode.path("precision").asInt(0));
        column.setScale(columnNode.path("scale").asInt(0));
        column.setColumnFamily(text(columnNode, "columnFamily"));
        JsonNode typeNode = columnNode.path("type");
        if (!typeNode.isMissingNode() && !typeNode.isNull()) {
            ColumnDataType columnDataType = new ColumnDataType(table.getSchema(), text(typeNode, "name"));
            columnDataType.setLocalTypeName(text(typeNode, "localTypeName"));
            columnDataType.setJdbcType(typeNode.path("jdbcType").asInt(0));
            columnDataType.setPrecision(typeNode.path("precision").asInt(0));
            columnDataType.setClassName(text(typeNode, "className"));
            column.setType(columnDataType);
        }
        return column;
    }

    private Schema parseSchema(JsonNode schemaNode) {
        if (schemaNode == null || schemaNode.isMissingNode() || schemaNode.isNull()) {
            return null;
        }
        String catalogName = text(schemaNode, "catalogName");
        String schemaName = text(schemaNode, "name");
        if (!StringUtils.hasText(schemaName)) {
            schemaName = text(schemaNode, "schemaName");
        }
        if (!StringUtils.hasText(catalogName) && !StringUtils.hasText(schemaName)) {
            return null;
        }
        return new Schema(catalogName, schemaName);
    }

    private Schema buildSchema(String schemaName) {
        return new Schema(null, normalizeSchemaName(schemaName));
    }

    private Column resolveColumn(Table table, Map<String, Column> columnMap, String columnName) {
        Column column = columnMap.get(columnName);
        if (column != null) {
            return column;
        }
        Column created = new Column(table, columnName);
        table.addColumn(created);
        columnMap.put(columnName, created);
        return created;
    }

    private Iterable<JsonNode> iterable(JsonNode node) {
        if (node == null || !node.isArray()) {
            return List.of();
        }
        List<JsonNode> nodes = new ArrayList<>();
        node.forEach(nodes::add);
        return nodes;
    }

    private String text(JsonNode node, String fieldName) {
        if (node == null || node.isMissingNode() || node.isNull()) {
            return null;
        }
        JsonNode target = node.path(fieldName);
        if (target.isMissingNode() || target.isNull()) {
            return null;
        }
        String value = target.asText();
        return StringUtils.hasText(value) ? value : null;
    }

    private boolean bool(JsonNode node, String fieldName) {
        return node != null && node.path(fieldName).asBoolean(false);
    }

    private String tableSchemaName(Table table) {
        return table == null || table.getSchema() == null ? "" : Objects.toString(table.getSchema().getName(), "");
    }

    private String normalizeSchemaName(String schemaName) {
        return StringUtils.hasText(schemaName) ? schemaName.trim() : "";
    }
}
