package com.hxf.api;

import com.hxf.api.dto.common.ApiResponse;
import com.hxf.api.dto.metadata.MetadataMode;
import com.hxf.api.dto.metadata.MetadataQueryRequest;
import com.hxf.lib.db.metamodel.*;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 元数据查询 API。
 * <p>
 * 支持两种查询模式，通过 {@code mode} 参数指定：
 * <ul>
 *   <li>{@code snapshot}（默认）：从已采集的快照查询</li>
 *   <li>{@code live}：从数据源实时查询</li>
 * </ul>
 *
 * <p>
 * {@code mode} 参数传递方式：
 * <ul>
 *   <li>GET 请求：通过 query parameter {@code ?mode=live}</li>
 *   <li>POST 请求：通过请求体中的 {@code mode} 字段</li>
 * </ul>
 */
@RequestMapping("/api/metadata")
public interface MetadataApi {

    @Operation(summary = "获取数据库元数据")
    @GetMapping
    ApiResponse<Database> getMetadata(@ModelAttribute MetadataQueryRequest request);

    @Operation(summary = "获取Schema列表")
    @GetMapping("/schemas")
    ApiResponse<List<Schema>> getSchemas(
            @RequestParam(required = false) String datasourceId,
            @RequestParam(required = false, defaultValue = "snapshot") String mode);

    @Operation(summary = "获取数据库表列表")
    @GetMapping("/tables")
    ApiResponse<List<Table>> getTables(@ModelAttribute MetadataQueryRequest request);

    @Operation(summary = "获取指定表详情")
    @GetMapping("/tables/{tableName}")
    ApiResponse<Table> getTable(
            @PathVariable String tableName,
            @RequestParam(required = false) String datasourceId,
            @RequestParam(required = false) String schemaName,
            @RequestParam(required = false, defaultValue = "snapshot") String mode,
            @RequestParam(required = false) String include);

    @Operation(summary = "获取指定表字段列表")
    @GetMapping("/tables/{tableName}/columns")
    ApiResponse<List<Column>> getColumns(
            @PathVariable String tableName,
            @RequestParam(required = false) String datasourceId,
            @RequestParam(required = false) String schemaName,
            @RequestParam(required = false, defaultValue = "snapshot") String mode);

    @Operation(summary = "获取指定表主键")
    @GetMapping("/tables/{tableName}/primary-key")
    ApiResponse<PrimaryKey> getPrimaryKey(
            @PathVariable String tableName,
            @RequestParam(required = false) String datasourceId,
            @RequestParam(required = false) String schemaName,
            @RequestParam(required = false, defaultValue = "snapshot") String mode);

    @Operation(summary = "获取指定表外键")
    @GetMapping("/tables/{tableName}/foreign-keys")
    ApiResponse<List<ForeignKey>> getForeignKeys(
            @PathVariable String tableName,
            @RequestParam(required = false) String datasourceId,
            @RequestParam(required = false) String schemaName,
            @RequestParam(required = false, defaultValue = "snapshot") String mode);

    @Operation(summary = "获取指定表索引")
    @GetMapping("/tables/{tableName}/indexes")
    ApiResponse<List<Index>> getIndexes(
            @PathVariable String tableName,
            @RequestParam(required = false) String datasourceId,
            @RequestParam(required = false) String schemaName,
            @RequestParam(required = false, defaultValue = "snapshot") String mode);
}
