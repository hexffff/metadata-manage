package com.hxf.api;

import com.hxf.api.dto.common.ApiResponse;
import com.hxf.api.dto.metadata.MetadataQueryRequest;
import com.hxf.lib.db.metamodel.*;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/api/metadata")
public interface MetadataApi {

    @Operation(summary = "获取数据库元数据")
    @GetMapping
    ApiResponse<Database> getMetadata(@ModelAttribute MetadataQueryRequest request);

    @Operation(summary = "获取Schema列表")
    @GetMapping("/schemas")
    ApiResponse<List<Schema>> getSchemas(@RequestParam(required = false) String datasourceId);

    @Operation(summary = "获取数据库表列表")
    @GetMapping("/tables")
    ApiResponse<List<Table>> getTables(@ModelAttribute MetadataQueryRequest request);

    @Operation(summary = "获取指定表详情")
    @GetMapping("/tables/{tableName}")
    ApiResponse<Table> getTable(@PathVariable String tableName,
                                @RequestParam(required = false) String datasourceId,
                                @RequestParam(required = false) String schemaName,
                                @RequestParam(required = false) String include);

    @Operation(summary = "获取指定表字段列表")
    @GetMapping("/tables/{tableName}/columns")
    ApiResponse<List<Column>> getColumns(@PathVariable String tableName,
                                         @RequestParam(required = false) String datasourceId,
                                         @RequestParam(required = false) String schemaName);

    @Operation(summary = "获取指定表主键")
    @GetMapping("/tables/{tableName}/primary-key")
    ApiResponse<PrimaryKey> getPrimaryKey(@PathVariable String tableName,
                                          @RequestParam(required = false) String datasourceId,
                                          @RequestParam(required = false) String schemaName);

    @Operation(summary = "获取指定表外键")
    @GetMapping("/tables/{tableName}/foreign-keys")
    ApiResponse<List<ForeignKey>> getForeignKeys(@PathVariable String tableName,
                                                 @RequestParam(required = false) String datasourceId,
                                                 @RequestParam(required = false) String schemaName);

    @Operation(summary = "获取指定表索引")
    @GetMapping("/tables/{tableName}/indexes")
    ApiResponse<List<Index>> getIndexes(@PathVariable String tableName,
                                        @RequestParam(required = false) String datasourceId,
                                        @RequestParam(required = false) String schemaName);
}
