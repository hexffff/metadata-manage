package com.hxf.mcp.tool;

import com.hxf.api.dto.datasource.DatasourceCreateRequest;
import com.hxf.api.dto.datasource.DatasourceResponse;
import com.hxf.api.dto.datasource.DatasourceTestResponse;
import com.hxf.api.dto.datasource.DatasourceUpdateRequest;
import com.hxf.service.datasource.DatasourceService;
import lombok.extern.slf4j.Slf4j;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 数据源管理 MCP Tools
 * 封装数据源管理的核心功能供AI调用
 */
@Slf4j
@Component
public class DatasourceTools {

    private final DatasourceService datasourceService;

    public DatasourceTools(DatasourceService datasourceService) {
        this.datasourceService = datasourceService;
    }

    /**
     * 根据名称解析数据源ID
     * 如果传入的是名称则查询ID，如果是ID则直接返回
     */
    public String resolveDatasourceId(String datasourceNameOrId) {
        if (datasourceNameOrId == null || datasourceNameOrId.isBlank()) {
            List<DatasourceResponse> datasources = datasourceService.list();
            return datasources.stream()
                    .filter(DatasourceResponse::isDefaultFlag)
                    .findFirst()
                    .map(DatasourceResponse::getId)
                    .orElseGet(() -> datasources.isEmpty() ? null : datasources.get(0).getId());
        }

        // 先尝试作为名称查找
        List<DatasourceResponse> datasources = datasourceService.list();
        for (DatasourceResponse ds : datasources) {
            if (ds.getName().equalsIgnoreCase(datasourceNameOrId)) {
                return ds.getId();
            }
        }

        // 如果没找到，尝试作为ID直接使用
        return datasourceNameOrId;
    }

    /**
     * 添加新数据源
     */
    @Tool(name = "add_datasource", description = "添加新的数据库连接数据源。支持MySQL、PostgreSQL、Oracle、SQLServer、SQLite等主流数据库")
    public DatasourceResponse addDatasource(
            @ToolParam(description = "数据源名称，用于标识") String name,
            @ToolParam(description = "数据库类型，如: MySQL, PostgreSQL, Oracle, SQLServer, SQLite, DB2, Hive") String dbType,
            @ToolParam(description = "JDBC连接URL，如: jdbc:mysql://localhost:3306/mydb") String jdbcUrl,
            @ToolParam(description = "数据库用户名") String username,
            @ToolParam(description = "数据库密码") String password,
            @ToolParam(description = "JDBC驱动类名，可选，系统会自动推断") String driverClassName,
            @ToolParam(description = "是否设为默认数据源", required = false) Boolean defaultFlag,
            @ToolParam(description = "是否启用", required = false) Boolean enabled
    ) {
        log.info("MCP: Adding datasource - {}", name);
        DatasourceCreateRequest request = new DatasourceCreateRequest();
        request.setName(name);
        request.setDbType(dbType);
        request.setJdbcUrl(jdbcUrl);
        request.setUsername(username);
        request.setPassword(password);
        request.setDriverClassName(driverClassName);
        request.setDefaultFlag(defaultFlag);
        request.setEnabled(enabled);
        return datasourceService.create(request);
    }

    /**
     * 获取所有数据源列表
     */
    @Tool(name = "list_datasources", description = "获取所有已配置的数据源列表")
    public List<DatasourceResponse> listDatasources() {
        log.info("MCP: Listing all datasources");
        return datasourceService.list();
    }

    /**
     * 获取指定数据源详情
     */
    @Tool(name = "get_datasource", description = "根据数据源名称获取详细信息。返回包含id、name、dbType、jdbcUrl、enabled等字段")
    public DatasourceResponse getDatasource(
            @ToolParam(description = "数据源名称（支持模糊匹配），或直接使用数据源ID") String datasourceName
    ) {
        log.info("MCP: Getting datasource by name - {}", datasourceName);
        String id = resolveDatasourceId(datasourceName);
        return datasourceService.get(id);
    }

    /**
     * 更新数据源
     */
    @Tool(name = "update_datasource", description = "更新已存在的数据源配置。根据名称查找数据源")
    public DatasourceResponse updateDatasource(
            @ToolParam(description = "数据源当前名称") String datasourceName,
            @ToolParam(description = "新的数据源名称", required = false) String newName,
            @ToolParam(description = "新的JDBC URL", required = false) String jdbcUrl,
            @ToolParam(description = "新的用户名", required = false) String username,
            @ToolParam(description = "新的密码", required = false) String password,
            @ToolParam(description = "新的数据库类型", required = false) String dbType,
            @ToolParam(description = "是否设为默认", required = false) Boolean defaultFlag,
            @ToolParam(description = "是否启用", required = false) Boolean enabled
    ) {
        log.info("MCP: Updating datasource - {}", datasourceName);
        String id = resolveDatasourceId(datasourceName);
        DatasourceUpdateRequest request = new DatasourceUpdateRequest();
        request.setName(newName);
        request.setJdbcUrl(jdbcUrl);
        request.setUsername(username);
        request.setPassword(password);
        request.setDbType(dbType);
        request.setDefaultFlag(defaultFlag);
        request.setEnabled(enabled);
        return datasourceService.update(id, request);
    }

    /**
     * 删除数据源
     */
    @Tool(name = "delete_datasource", description = "删除指定的数据源，根据名称删除")
    public String deleteDatasource(
            @ToolParam(description = "数据源名称") String datasourceName
    ) {
        log.info("MCP: Deleting datasource - {}", datasourceName);
        String id = resolveDatasourceId(datasourceName);
        DatasourceResponse ds = datasourceService.get(id);
        datasourceService.delete(id);
        return "数据源已删除: " + ds.getName();
    }

    /**
     * 测试数据源连接
     */
    @Tool(name = "test_datasource_connection", description = "测试数据源连接是否成功，返回数据库产品名称、版本等信息")
    public DatasourceTestResponse testDatasourceConnection(
            @ToolParam(description = "数据源名称（或ID）") String datasourceName
    ) {
        log.info("MCP: Testing datasource connection - {}", datasourceName);
        String id = resolveDatasourceId(datasourceName);
        return datasourceService.test(id);
    }
}
