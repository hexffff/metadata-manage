package com.hxf.service;

import com.hxf.api.dto.metadata.MetadataMode;
import com.hxf.api.dto.metadata.MetadataQueryRequest;
import com.hxf.api.dto.sql.CreateTableSqlRequest;
import com.hxf.api.dto.sql.DeleteSqlRequest;
import com.hxf.api.dto.sql.InsertSqlRequest;
import com.hxf.api.dto.sql.SelectSqlRequest;
import com.hxf.api.dto.sql.UpdateSqlRequest;
import com.hxf.lib.db.metamodel.*;

import java.util.List;

/**
 * 元数据查询服务接口。
 * <p>
 * 支持两种查询模式，通过 {@code mode} 参数指定：
 * <ul>
 *   <li>{@code SNAPSHOT}（默认）：从已采集的快照查询，数据来源 {@code mm_metadata_snapshot} 表</li>
 *   <li>{@code LIVE}：从数据源实时查询，直接连接数据库获取最新元数据</li>
 * </ul>
 *
 * <p>
 * {@code mode} 参数的传递方式：
 * <ul>
 *   <li>包含 {@link MetadataQueryRequest} 的方法：从 {@code request.getMode()} 获取</li>
 *   <li>其他方法：通过新增的 {@code mode} 参数指定，默认 {@code SNAPSHOT}</li>
 * </ul>
 */
public interface MetadataService {

    /**
     * 获取完整数据库元数据。
     * <p>
     * mode 从 {@code request.getMode()} 获取。
     */
    Database getMetadata(MetadataQueryRequest request);

    /**
     * 获取 Schema 列表。
     *
     * @param datasourceId 数据源ID
     * @param mode         查询模式，{@code null} 时默认 {@code SNAPSHOT}
     */
    List<Schema> getSchemas(String datasourceId, MetadataMode mode);

    /**
     * 获取表列表。
     * <p>
     * mode 从 {@code request.getMode()} 获取。
     */
    List<Table> getTables(MetadataQueryRequest request);

    /**
     * 获取指定表详情。
     *
     * @param datasourceId 数据源ID
     * @param schemaName   Schema名称
     * @param tableName    表名
     * @param include      包含的元数据详情（columns, primaryKeys 等）
     * @param mode         查询模式，{@code null} 时默认 {@code SNAPSHOT}
     */
    Table getTable(String datasourceId, String schemaName, String tableName, String include, MetadataMode mode);

    /**
     * 获取指定表的字段列表。
     */
    List<Column> getColumns(String datasourceId, String schemaName, String tableName, MetadataMode mode);

    /**
     * 获取指定表的主键。
     */
    PrimaryKey getPrimaryKey(String datasourceId, String schemaName, String tableName, MetadataMode mode);

    /**
     * 获取指定表的外键。
     */
    List<ForeignKey> getForeignKeys(String datasourceId, String schemaName, String tableName, MetadataMode mode);

    /**
     * 获取指定表的索引。
     */
    List<Index> getIndexes(String datasourceId, String schemaName, String tableName, MetadataMode mode);

    // ========== SQL 生成方法（不需要 mode 参数） ==========

    String generateCreateTableSql(CreateTableSqlRequest request);

    String generateInsertSql(InsertSqlRequest request);

    String generateSelectSql(SelectSqlRequest request);

    String generateUpdateSql(UpdateSqlRequest request);

    String generateDeleteSql(DeleteSqlRequest request);
}
