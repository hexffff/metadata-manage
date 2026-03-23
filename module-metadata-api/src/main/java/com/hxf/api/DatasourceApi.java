package com.hxf.api;

import com.hxf.api.dto.common.ApiResponse;
import com.hxf.api.dto.datasource.DatasourceCreateRequest;
import com.hxf.api.dto.datasource.DatasourceResponse;
import com.hxf.api.dto.datasource.DatasourceTestResponse;
import com.hxf.api.dto.datasource.DatasourceUpdateRequest;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/api/datasources")
public interface DatasourceApi {

    @Operation(summary = "新增数据源")
    @PostMapping
    ApiResponse<DatasourceResponse> createDatasource(@RequestBody DatasourceCreateRequest request);

    @Operation(summary = "查询数据源列表")
    @GetMapping
    ApiResponse<List<DatasourceResponse>> listDatasources();

    @Operation(summary = "查询数据源详情")
    @GetMapping("/{id}")
    ApiResponse<DatasourceResponse> getDatasource(@PathVariable String id);

    @Operation(summary = "更新数据源")
    @PutMapping("/{id}")
    ApiResponse<DatasourceResponse> updateDatasource(@PathVariable String id, @RequestBody DatasourceUpdateRequest request);

    @Operation(summary = "删除数据源")
    @DeleteMapping("/{id}")
    ApiResponse<Void> deleteDatasource(@PathVariable String id);

    @Operation(summary = "测试数据源连接")
    @PostMapping("/{id}/test")
    ApiResponse<DatasourceTestResponse> testDatasource(@PathVariable String id);
}
