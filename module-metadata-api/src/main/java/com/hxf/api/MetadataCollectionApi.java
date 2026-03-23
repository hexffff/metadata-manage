package com.hxf.api;

import com.hxf.api.dto.common.ApiResponse;
import com.hxf.api.dto.metadata.MetadataCollectRequest;
import com.hxf.api.dto.metadata.MetadataCollectionResponse;
import com.hxf.lib.db.metamodel.Schema;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@RequestMapping("/api/metadata-collections")
public interface MetadataCollectionApi {

    @Operation(summary = "查询采集记录")
    @GetMapping
    ApiResponse<List<MetadataCollectionResponse>> listCollections();

    @Operation(summary = "查询源数据源Schema列表")
    @GetMapping("/source-schemas")
    ApiResponse<List<Schema>> listSourceSchemas(@RequestParam String datasourceId);

    @Operation(summary = "执行元数据采集")
    @PostMapping("/execute")
    ApiResponse<MetadataCollectionResponse> collect(@RequestBody MetadataCollectRequest request);
}
