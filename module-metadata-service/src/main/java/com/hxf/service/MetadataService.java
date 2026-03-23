package com.hxf.service;

import com.hxf.api.dto.metadata.MetadataQueryRequest;
import com.hxf.api.dto.sql.CreateTableSqlRequest;
import com.hxf.api.dto.sql.DeleteSqlRequest;
import com.hxf.api.dto.sql.InsertSqlRequest;
import com.hxf.api.dto.sql.SelectSqlRequest;
import com.hxf.api.dto.sql.UpdateSqlRequest;
import com.hxf.lib.db.metamodel.*;

import java.util.List;

public interface MetadataService {

    Database getMetadata(MetadataQueryRequest request);

    List<Schema> getSchemas(String datasourceId);

    List<Table> getTables(MetadataQueryRequest request);

    Table getTable(String datasourceId, String schemaName, String tableName, String include);

    List<Column> getColumns(String datasourceId, String schemaName, String tableName);

    PrimaryKey getPrimaryKey(String datasourceId, String schemaName, String tableName);

    List<ForeignKey> getForeignKeys(String datasourceId, String schemaName, String tableName);

    List<Index> getIndexes(String datasourceId, String schemaName, String tableName);

    String generateCreateTableSql(CreateTableSqlRequest request);

    String generateInsertSql(InsertSqlRequest request);

    String generateSelectSql(SelectSqlRequest request);

    String generateUpdateSql(UpdateSqlRequest request);

    String generateDeleteSql(DeleteSqlRequest request);
}
