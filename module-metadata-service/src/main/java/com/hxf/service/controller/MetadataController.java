package com.hxf.service.controller;

import com.hxf.api.MetadataApi;
import com.hxf.api.dto.common.ApiResponse;
import com.hxf.api.dto.metadata.MetadataQueryRequest;
import com.hxf.lib.db.metamodel.*;
import com.hxf.service.MetadataService;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class MetadataController implements MetadataApi {

    private final MetadataService metadataService;

    public MetadataController(MetadataService metadataService) {
        this.metadataService = metadataService;
    }

    @Override
    public ApiResponse<Database> getMetadata(MetadataQueryRequest request) {
        return ApiResponse.success(metadataService.getMetadata(request));
    }

    @Override
    public ApiResponse<List<Schema>> getSchemas(String datasourceId) {
        return ApiResponse.success(metadataService.getSchemas(datasourceId));
    }

    @Override
    public ApiResponse<List<Table>> getTables(MetadataQueryRequest request) {
        return ApiResponse.success(metadataService.getTables(request));
    }

    @Override
    public ApiResponse<Table> getTable(String tableName, String datasourceId, String schemaName, String include) {
        return ApiResponse.success(metadataService.getTable(datasourceId, schemaName, tableName, include));
    }

    @Override
    public ApiResponse<List<Column>> getColumns(String tableName, String datasourceId, String schemaName) {
        return ApiResponse.success(metadataService.getColumns(datasourceId, schemaName, tableName));
    }

    @Override
    public ApiResponse<PrimaryKey> getPrimaryKey(String tableName, String datasourceId, String schemaName) {
        return ApiResponse.success(metadataService.getPrimaryKey(datasourceId, schemaName, tableName));
    }

    @Override
    public ApiResponse<List<ForeignKey>> getForeignKeys(String tableName, String datasourceId, String schemaName) {
        return ApiResponse.success(metadataService.getForeignKeys(datasourceId, schemaName, tableName));
    }

    @Override
    public ApiResponse<List<Index>> getIndexes(String tableName, String datasourceId, String schemaName) {
        return ApiResponse.success(metadataService.getIndexes(datasourceId, schemaName, tableName));
    }
}
