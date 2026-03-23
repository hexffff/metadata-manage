package com.hxf.service.controller;

import com.hxf.api.SqlGeneratorApi;
import com.hxf.api.dto.common.ApiResponse;
import com.hxf.api.dto.sql.CreateTableSqlRequest;
import com.hxf.api.dto.sql.DeleteSqlRequest;
import com.hxf.api.dto.sql.InsertSqlRequest;
import com.hxf.api.dto.sql.SelectSqlRequest;
import com.hxf.api.dto.sql.UpdateSqlRequest;
import com.hxf.service.MetadataService;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SqlGeneratorController implements SqlGeneratorApi {

    private final MetadataService metadataService;

    public SqlGeneratorController(MetadataService metadataService) {
        this.metadataService = metadataService;
    }

    @Override
    public ApiResponse<String> generateCreateTableSql(CreateTableSqlRequest request) {
        return ApiResponse.success(metadataService.generateCreateTableSql(request));
    }

    @Override
    public ApiResponse<String> generateInsertSql(InsertSqlRequest request) {
        return ApiResponse.success(metadataService.generateInsertSql(request));
    }

    @Override
    public ApiResponse<String> generateSelectSql(SelectSqlRequest request) {
        return ApiResponse.success(metadataService.generateSelectSql(request));
    }

    @Override
    public ApiResponse<String> generateUpdateSql(UpdateSqlRequest request) {
        return ApiResponse.success(metadataService.generateUpdateSql(request));
    }

    @Override
    public ApiResponse<String> generateDeleteSql(DeleteSqlRequest request) {
        return ApiResponse.success(metadataService.generateDeleteSql(request));
    }
}
