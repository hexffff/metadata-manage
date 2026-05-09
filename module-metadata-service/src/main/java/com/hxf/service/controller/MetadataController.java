package com.hxf.service.controller;

import com.hxf.api.MetadataApi;
import com.hxf.api.dto.common.ApiResponse;
import com.hxf.api.dto.metadata.MetadataMode;
import com.hxf.api.dto.metadata.MetadataQueryRequest;
import com.hxf.lib.db.metamodel.*;
import com.hxf.service.MetadataService;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 元数据查询 Controller。
 * <p>
 * 实现 {@link MetadataApi} 接口，暴露 REST API。
 * <p>
 * 支持通过 {@code mode} 参数指定查询模式：
 * <ul>
 *   <li>{@code snapshot}（默认）：从已采集的快照查询</li>
 *   <li>{@code live}：从数据源实时查询</li>
 * </ul>
 */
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
    public ApiResponse<List<Schema>> getSchemas(String datasourceId, String mode) {
        MetadataMode metadataMode = MetadataMode.fromString(mode);
        return ApiResponse.success(metadataService.getSchemas(datasourceId, metadataMode));
    }

    @Override
    public ApiResponse<List<Table>> getTables(MetadataQueryRequest request) {
        return ApiResponse.success(metadataService.getTables(request));
    }

    @Override
    public ApiResponse<Table> getTable(String tableName, String datasourceId, String schemaName, String include, String mode) {
        MetadataMode metadataMode = MetadataMode.fromString(mode);
        return ApiResponse.success(metadataService.getTable(datasourceId, schemaName, tableName, include, metadataMode));
    }

    @Override
    public ApiResponse<List<Column>> getColumns(String tableName, String datasourceId, String schemaName, String mode) {
        MetadataMode metadataMode = MetadataMode.fromString(mode);
        return ApiResponse.success(metadataService.getColumns(datasourceId, schemaName, tableName, metadataMode));
    }

    @Override
    public ApiResponse<PrimaryKey> getPrimaryKey(String tableName, String datasourceId, String schemaName, String mode) {
        MetadataMode metadataMode = MetadataMode.fromString(mode);
        return ApiResponse.success(metadataService.getPrimaryKey(datasourceId, schemaName, tableName, metadataMode));
    }

    @Override
    public ApiResponse<List<ForeignKey>> getForeignKeys(String tableName, String datasourceId, String schemaName, String mode) {
        MetadataMode metadataMode = MetadataMode.fromString(mode);
        return ApiResponse.success(metadataService.getForeignKeys(datasourceId, schemaName, tableName, metadataMode));
    }

    @Override
    public ApiResponse<List<Index>> getIndexes(String tableName, String datasourceId, String schemaName, String mode) {
        MetadataMode metadataMode = MetadataMode.fromString(mode);
        return ApiResponse.success(metadataService.getIndexes(datasourceId, schemaName, tableName, metadataMode));
    }
}
