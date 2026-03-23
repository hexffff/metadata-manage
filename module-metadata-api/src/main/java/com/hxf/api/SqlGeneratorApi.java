package com.hxf.api;

import com.hxf.api.dto.common.ApiResponse;
import com.hxf.api.dto.sql.CreateTableSqlRequest;
import com.hxf.api.dto.sql.DeleteSqlRequest;
import com.hxf.api.dto.sql.InsertSqlRequest;
import com.hxf.api.dto.sql.SelectSqlRequest;
import com.hxf.api.dto.sql.UpdateSqlRequest;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/api/sql")
public interface SqlGeneratorApi {

    @Operation(summary = "生成创建表SQL")
    @PostMapping("/create-table")
    ApiResponse<String> generateCreateTableSql(@RequestBody CreateTableSqlRequest request);

    @Operation(summary = "生成插入SQL")
    @PostMapping("/insert")
    ApiResponse<String> generateInsertSql(@RequestBody InsertSqlRequest request);

    @Operation(summary = "生成查询SQL")
    @PostMapping("/select")
    ApiResponse<String> generateSelectSql(@RequestBody SelectSqlRequest request);

    @Operation(summary = "生成更新SQL")
    @PostMapping("/update")
    ApiResponse<String> generateUpdateSql(@RequestBody UpdateSqlRequest request);

    @Operation(summary = "生成删除SQL")
    @PostMapping("/delete")
    ApiResponse<String> generateDeleteSql(@RequestBody DeleteSqlRequest request);
}
