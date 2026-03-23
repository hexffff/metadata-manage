package com.hxf.service.datasource;

import com.hxf.api.dto.datasource.DatasourceCreateRequest;
import com.hxf.api.dto.datasource.DatasourceResponse;
import com.hxf.api.dto.datasource.DatasourceTestResponse;
import com.hxf.api.dto.datasource.DatasourceUpdateRequest;
import com.hxf.lib.db.constants.DatabaseType;
import com.hxf.lib.db.dialect.DBServices;
import com.hxf.lib.db.metamodel.DatabaseInfo;
import com.hxf.service.exception.BadRequestException;
import com.hxf.service.exception.ErrorCodes;
import com.hxf.service.exception.NotFoundException;
import com.hxf.service.exception.ServiceException;
import jakarta.annotation.PostConstruct;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class DatasourceServiceImpl implements DatasourceService {

    private static final String DEFAULT_ID = "default";

    private final Map<String, ManagedDatasource> datasourceStore = new ConcurrentHashMap<>();
    private final DataSource defaultDataSource;
    private final Environment environment;
    private final JdbcTemplate jdbcTemplate;

    public DatasourceServiceImpl(DataSource defaultDataSource, Environment environment, JdbcTemplate jdbcTemplate) {
        this.defaultDataSource = defaultDataSource;
        this.environment = environment;
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    public void initializeDefaultDatasource() {
        ManagedDatasource existing = findDatasourceRecord(DEFAULT_ID);
        ManagedDatasource managedDatasource = new ManagedDatasource();
        managedDatasource.setId(DEFAULT_ID);
        managedDatasource.setName("默认数据源");
        managedDatasource.setJdbcUrl(environment.getProperty("spring.datasource.url", ""));
        managedDatasource.setUsername(environment.getProperty("spring.datasource.username", ""));
        managedDatasource.setPassword(environment.getProperty("spring.datasource.password", ""));
        managedDatasource.setDriverClassName(environment.getProperty("spring.datasource.driver-class-name", ""));
        managedDatasource.setDefaultFlag(existing == null || existing.isDefaultFlag());
        managedDatasource.setEnabled(existing == null || existing.isEnabled());
        managedDatasource.setSystemPreset(true);
        managedDatasource.setDbType(detectDatabaseType(defaultDataSource).name());
        if (existing == null) {
            jdbcTemplate.update(
                    "INSERT INTO mm_datasource (id, name, db_type, jdbc_url, username, password, driver_class_name, default_flag, enabled, system_preset) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    managedDatasource.getId(),
                    managedDatasource.getName(),
                    managedDatasource.getDbType(),
                    managedDatasource.getJdbcUrl(),
                    managedDatasource.getUsername(),
                    managedDatasource.getPassword(),
                    managedDatasource.getDriverClassName(),
                    managedDatasource.isDefaultFlag(),
                    managedDatasource.isEnabled(),
                    managedDatasource.isSystemPreset()
            );
        } else {
            jdbcTemplate.update(
                    "UPDATE mm_datasource SET name = ?, db_type = ?, jdbc_url = ?, username = ?, password = ?, driver_class_name = ?, system_preset = 1 WHERE id = ?",
                    managedDatasource.getName(),
                    managedDatasource.getDbType(),
                    managedDatasource.getJdbcUrl(),
                    managedDatasource.getUsername(),
                    managedDatasource.getPassword(),
                    managedDatasource.getDriverClassName(),
                    DEFAULT_ID
            );
        }
        ensureDefaultDatasource();
        refreshDatasourceCache();
    }

    @Override
    public DatasourceResponse create(DatasourceCreateRequest request) {
        validateCreateRequest(request);
        ManagedDatasource managedDatasource = buildManagedDatasource(request);
        managedDatasource.setId(UUID.randomUUID().toString().replace("-", ""));
        managedDatasource.setSystemPreset(false);
        if (managedDatasource.isDefaultFlag()) {
            clearDefaultFlags();
        }
        jdbcTemplate.update(
                "INSERT INTO mm_datasource (id, name, db_type, jdbc_url, username, password, driver_class_name, default_flag, enabled, system_preset) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                managedDatasource.getId(),
                managedDatasource.getName(),
                managedDatasource.getDbType(),
                managedDatasource.getJdbcUrl(),
                managedDatasource.getUsername(),
                managedDatasource.getPassword(),
                managedDatasource.getDriverClassName(),
                managedDatasource.isDefaultFlag(),
                managedDatasource.isEnabled(),
                managedDatasource.isSystemPreset()
        );
        ensureDefaultDatasource();
        refreshDatasourceCache();
        return toResponse(managedDatasource);
    }

    @Override
    public List<DatasourceResponse> list() {
        ensureCacheLoaded();
        List<DatasourceResponse> responses = new ArrayList<>();
        datasourceStore.values().stream()
                .sorted(Comparator.comparing(ManagedDatasource::isDefaultFlag, Comparator.reverseOrder())
                        .thenComparing(ManagedDatasource::isSystemPreset, Comparator.reverseOrder())
                        .thenComparing(ManagedDatasource::getName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .forEach(item -> responses.add(toResponse(item)));
        return responses;
    }

    @Override
    public DatasourceResponse get(String id) {
        return toResponse(getManagedDatasource(id));
    }

    @Override
    public DatasourceResponse update(String id, DatasourceUpdateRequest request) {
        ManagedDatasource existing = getManagedDatasource(id);
        if (existing.isSystemPreset()) {
            throw new BadRequestException("默认内置数据源不支持修改");
        }
        if (request == null) {
            throw new BadRequestException("更新请求不能为空");
        }

        DatasourceCreateRequest mergedRequest = new DatasourceCreateRequest();
        mergedRequest.setName(StringUtils.hasText(request.getName()) ? request.getName() : existing.getName());
        mergedRequest.setDbType(StringUtils.hasText(request.getDbType()) ? request.getDbType() : existing.getDbType());
        mergedRequest.setJdbcUrl(StringUtils.hasText(request.getJdbcUrl()) ? request.getJdbcUrl() : existing.getJdbcUrl());
        mergedRequest.setUsername(StringUtils.hasText(request.getUsername()) ? request.getUsername() : existing.getUsername());
        mergedRequest.setPassword(StringUtils.hasText(request.getPassword()) ? request.getPassword() : existing.getPassword());
        mergedRequest.setDriverClassName(StringUtils.hasText(request.getDriverClassName()) ? request.getDriverClassName() : existing.getDriverClassName());
        mergedRequest.setDefaultFlag(request.getDefaultFlag() != null ? request.getDefaultFlag() : existing.isDefaultFlag());
        mergedRequest.setEnabled(request.getEnabled() != null ? request.getEnabled() : existing.isEnabled());

        ManagedDatasource updated = buildManagedDatasource(mergedRequest);
        updated.setId(existing.getId());
        updated.setSystemPreset(false);
        if (updated.isDefaultFlag()) {
            clearDefaultFlags();
        }
        jdbcTemplate.update(
                "UPDATE mm_datasource SET name = ?, db_type = ?, jdbc_url = ?, username = ?, password = ?, driver_class_name = ?, default_flag = ?, enabled = ?, system_preset = 0 WHERE id = ?",
                updated.getName(),
                updated.getDbType(),
                updated.getJdbcUrl(),
                updated.getUsername(),
                updated.getPassword(),
                updated.getDriverClassName(),
                updated.isDefaultFlag(),
                updated.isEnabled(),
                id
        );
        ensureDefaultDatasource();
        refreshDatasourceCache();
        return toResponse(updated);
    }

    @Override
    public void delete(String id) {
        ManagedDatasource existing = getManagedDatasource(id);
        if (existing.isSystemPreset()) {
            throw new BadRequestException("默认内置数据源不支持删除");
        }
        jdbcTemplate.update("DELETE FROM mm_datasource WHERE id = ?", id);
        ensureDefaultDatasource();
        refreshDatasourceCache();
    }

    @Override
    public DatasourceTestResponse test(String id) {
        ManagedDatasource managedDatasource = getManagedDatasource(id);
        return testConnection(materializeDataSource(managedDatasource));
    }

    @Override
    public DataSource resolveDataSource(String datasourceId) {
        ManagedDatasource managedDatasource = StringUtils.hasText(datasourceId)
                ? getManagedDatasource(datasourceId)
                : getDefaultManagedDatasource();
        if (!managedDatasource.isEnabled()) {
            throw new BadRequestException("数据源已被禁用: " + managedDatasource.getName());
        }
        return materializeDataSource(managedDatasource);
    }

    @Override
    public DatabaseType resolveDatabaseType(String datasourceId, String explicitDatabaseType) {
        DatabaseType databaseType = parseDatabaseType(explicitDatabaseType);
        if (!DatabaseType.Unknown.equals(databaseType)) {
            return databaseType;
        }
        ManagedDatasource managedDatasource = StringUtils.hasText(datasourceId)
                ? getManagedDatasource(datasourceId)
                : getDefaultManagedDatasource();
        databaseType = parseDatabaseType(managedDatasource.getDbType());
        if (!DatabaseType.Unknown.equals(databaseType)) {
            return databaseType;
        }
        return detectDatabaseType(materializeDataSource(managedDatasource));
    }

    private ManagedDatasource buildManagedDatasource(DatasourceCreateRequest request) {
        DataSource dataSource = buildDataSource(request);
        DatasourceTestResponse testResponse = testConnection(dataSource);

        ManagedDatasource managedDatasource = new ManagedDatasource();
        managedDatasource.setName(request.getName().trim());
        managedDatasource.setJdbcUrl(request.getJdbcUrl().trim());
        managedDatasource.setUsername(request.getUsername());
        managedDatasource.setPassword(request.getPassword());
        managedDatasource.setDriverClassName(resolveDriverClassName(request.getDbType(), request.getJdbcUrl(), request.getDriverClassName()));
        managedDatasource.setDefaultFlag(Boolean.TRUE.equals(request.getDefaultFlag()));
        managedDatasource.setEnabled(request.getEnabled() == null || request.getEnabled());
        managedDatasource.setDbType(parseDatabaseType(request.getDbType(), testResponse.getProductName()).name());
        managedDatasource.setDataSource(dataSource);
        return managedDatasource;
    }

    private DataSource buildDataSource(DatasourceCreateRequest request) {
        return buildDataSource(request.getDbType(), request.getJdbcUrl(), request.getUsername(), request.getPassword(), request.getDriverClassName());
    }

    private DataSource buildDataSource(String dbType, String jdbcUrl, String username, String password, String requestDriverClassName) {
        String driverClassName = resolveDriverClassName(dbType, jdbcUrl, requestDriverClassName);
        try {
            return DataSourceBuilder.create()
                    .driverClassName(driverClassName)
                    .url(jdbcUrl)
                    .username(username)
                    .password(password)
                    .build();
        } catch (RuntimeException ex) {
            throw new BadRequestException("驱动初始化失败，请检查 driverClassName 是否正确，或先在项目中引入对应 JDBC 驱动: " + driverClassName);
        }
    }

    private DataSource materializeDataSource(ManagedDatasource managedDatasource) {
        if (managedDatasource.getDataSource() != null) {
            return managedDatasource.getDataSource();
        }
        if (DEFAULT_ID.equals(managedDatasource.getId())) {
            managedDatasource.setDataSource(defaultDataSource);
            return defaultDataSource;
        }
        DataSource dataSource = buildDataSource(
                managedDatasource.getDbType(),
                managedDatasource.getJdbcUrl(),
                managedDatasource.getUsername(),
                managedDatasource.getPassword(),
                managedDatasource.getDriverClassName()
        );
        managedDatasource.setDataSource(dataSource);
        return dataSource;
    }

    private DatasourceTestResponse testConnection(DataSource dataSource) {
        try (Connection connection = dataSource.getConnection()) {
            DatabaseInfo databaseInfo = DBServices.getDatabaseInfo(connection);
            DatasourceTestResponse response = new DatasourceTestResponse();
            response.setSuccess(true);
            response.setProductName(databaseInfo.getProductName());
            response.setMajorVersion(databaseInfo.getMajorVersion());
            response.setMinorVersion(databaseInfo.getMinorVersion());
            response.setMessage("连接成功");
            return response;
        } catch (SQLException ex) {
            throw new ServiceException(ErrorCodes.DATASOURCE_CONNECT_FAILED, "数据源连接失败: " + ex.getMessage(), ex);
        }
    }

    private ManagedDatasource getManagedDatasource(String id) {
        if (!StringUtils.hasText(id)) {
            throw new BadRequestException("数据源ID不能为空");
        }
        ensureCacheLoaded();
        ManagedDatasource managedDatasource = datasourceStore.get(id);
        if (managedDatasource == null) {
            throw new NotFoundException(ErrorCodes.DATASOURCE_NOT_FOUND, "数据源不存在: " + id);
        }
        return managedDatasource;
    }

    private ManagedDatasource getDefaultManagedDatasource() {
        ensureCacheLoaded();
        return datasourceStore.values().stream()
                .filter(ManagedDatasource::isDefaultFlag)
                .findFirst()
                .orElseGet(() -> datasourceStore.get(DEFAULT_ID));
    }

    private void validateCreateRequest(DatasourceCreateRequest request) {
        if (request == null) {
            throw new BadRequestException("数据源请求不能为空");
        }
        if (!StringUtils.hasText(request.getName())) {
            throw new BadRequestException("数据源名称不能为空");
        }
        if (!StringUtils.hasText(request.getJdbcUrl())) {
            throw new BadRequestException("JDBC URL不能为空");
        }
    }

    private DatasourceResponse toResponse(ManagedDatasource managedDatasource) {
        DatasourceResponse response = new DatasourceResponse();
        response.setId(managedDatasource.getId());
        response.setName(managedDatasource.getName());
        response.setDbType(managedDatasource.getDbType());
        response.setJdbcUrl(managedDatasource.getJdbcUrl());
        response.setUsername(managedDatasource.getUsername());
        response.setDriverClassName(managedDatasource.getDriverClassName());
        response.setDefaultFlag(managedDatasource.isDefaultFlag());
        response.setEnabled(managedDatasource.isEnabled());
        response.setSystemPreset(managedDatasource.isSystemPreset());
        return response;
    }

    private void clearDefaultFlags() {
        jdbcTemplate.update("UPDATE mm_datasource SET default_flag = 0 WHERE default_flag = 1");
    }

    private boolean hasAnyDefault() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(1) FROM mm_datasource WHERE default_flag = 1", Integer.class);
        return count != null && count > 0;
    }

    private void ensureDefaultDatasource() {
        if (hasAnyDefault()) {
            return;
        }
        ManagedDatasource defaultDatasourceRecord = findDatasourceRecord(DEFAULT_ID);
        if (defaultDatasourceRecord != null) {
            jdbcTemplate.update("UPDATE mm_datasource SET default_flag = 1, enabled = 1 WHERE id = ?", DEFAULT_ID);
            return;
        }
        List<String> ids = jdbcTemplate.query("SELECT id FROM mm_datasource ORDER BY system_preset DESC, name ASC", (rs, rowNum) -> rs.getString("id"));
        if (!ids.isEmpty()) {
            jdbcTemplate.update("UPDATE mm_datasource SET default_flag = 1 WHERE id = ?", ids.get(0));
        }
    }

    private DatabaseType detectDatabaseType(DataSource dataSource) {
        DatasourceTestResponse response = testConnection(dataSource);
        DatabaseType databaseType = parseDatabaseType(response.getProductName());
        if (DatabaseType.Unknown.equals(databaseType)) {
            throw new ServiceException(ErrorCodes.UNSUPPORTED_DATABASE_TYPE,
                    "暂不支持识别的数据源类型: " + response.getProductName());
        }
        return databaseType;
    }

    private DatabaseType parseDatabaseType(String... values) {
        for (String value : values) {
            if (!StringUtils.hasText(value)) {
                continue;
            }
            for (DatabaseType candidate : DatabaseType.values()) {
                if (candidate.name().equalsIgnoreCase(value) || candidate.getName().equalsIgnoreCase(value)) {
                    return candidate;
                }
            }
        }
        return DatabaseType.Unknown;
    }

    private String resolveDriverClassName(String dbType, String jdbcUrl, String requestDriverClassName) {
        if (StringUtils.hasText(requestDriverClassName)) {
            return requestDriverClassName;
        }
        if (StringUtils.hasText(jdbcUrl)) {
            String normalizedUrl = jdbcUrl.toLowerCase();
            if (normalizedUrl.startsWith("jdbc:mysql:")) {
                return "com.mysql.cj.jdbc.Driver";
            }
            if (normalizedUrl.startsWith("jdbc:postgresql:")) {
                return "org.postgresql.Driver";
            }
            if (normalizedUrl.startsWith("jdbc:oracle:")) {
                return "oracle.jdbc.OracleDriver";
            }
            if (normalizedUrl.startsWith("jdbc:sqlserver:")) {
                return "com.microsoft.sqlserver.jdbc.SQLServerDriver";
            }
            if (normalizedUrl.startsWith("jdbc:sqlite:")) {
                return "org.sqlite.JDBC";
            }
        }

        DatabaseType databaseType = parseDatabaseType(dbType);
        return switch (databaseType) {
            case MySQL -> "com.mysql.cj.jdbc.Driver";
            case PostgreSQL -> "org.postgresql.Driver";
            case Oracle -> "oracle.jdbc.OracleDriver";
            case SQLServer, SQLServer2000 -> "com.microsoft.sqlserver.jdbc.SQLServerDriver";
            case SQLite -> "org.sqlite.JDBC";
            default -> throw new BadRequestException("无法推断驱动类，请显式传入driverClassName");
        };
    }

    private void ensureCacheLoaded() {
        if (datasourceStore.isEmpty()) {
            refreshDatasourceCache();
        }
    }

    private void refreshDatasourceCache() {
        List<ManagedDatasource> records = jdbcTemplate.query(
                "SELECT id, name, db_type, jdbc_url, username, password, driver_class_name, default_flag, enabled, system_preset FROM mm_datasource",
                (rs, rowNum) -> mapDatasource(rs)
        );
        datasourceStore.clear();
        for (ManagedDatasource record : records) {
            datasourceStore.put(record.getId(), record);
        }
    }

    private ManagedDatasource findDatasourceRecord(String id) {
        List<ManagedDatasource> records = jdbcTemplate.query(
                "SELECT id, name, db_type, jdbc_url, username, password, driver_class_name, default_flag, enabled, system_preset FROM mm_datasource WHERE id = ?",
                (rs, rowNum) -> mapDatasource(rs),
                id
        );
        return records.isEmpty() ? null : records.get(0);
    }

    private ManagedDatasource mapDatasource(java.sql.ResultSet rs) throws SQLException {
        ManagedDatasource datasource = new ManagedDatasource();
        datasource.setId(rs.getString("id"));
        datasource.setName(rs.getString("name"));
        datasource.setDbType(rs.getString("db_type"));
        datasource.setJdbcUrl(rs.getString("jdbc_url"));
        datasource.setUsername(rs.getString("username"));
        datasource.setPassword(rs.getString("password"));
        datasource.setDriverClassName(rs.getString("driver_class_name"));
        datasource.setDefaultFlag(rs.getBoolean("default_flag"));
        datasource.setEnabled(rs.getBoolean("enabled"));
        datasource.setSystemPreset(rs.getBoolean("system_preset"));
        return datasource;
    }
}
