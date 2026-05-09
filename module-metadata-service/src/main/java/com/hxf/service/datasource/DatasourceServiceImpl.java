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
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 数据源服务实现。
 * <p>
 * 使用 {@link DatasourceRepository} 持久化，支持默认数据源和动态注册。
 */
@Service
public class DatasourceServiceImpl implements DatasourceService {

    private static final String DEFAULT_ID = "default";

    private final DatasourceRepository datasourceRepository;
    private final DataSource defaultDataSource;
    private final Environment environment;

    public DatasourceServiceImpl(DatasourceRepository datasourceRepository,
                                  DataSource defaultDataSource,
                                  Environment environment) {
        this.datasourceRepository = datasourceRepository;
        this.defaultDataSource = defaultDataSource;
        this.environment = environment;
    }

    @PostConstruct
    public void initializeDefaultDatasource() {
        Optional<ManagedDatasource> existingOpt = datasourceRepository.findById(DEFAULT_ID);
        ManagedDatasource managedDatasource = new ManagedDatasource();
        managedDatasource.setId(DEFAULT_ID);

        if (existingOpt.isPresent()) {
            ManagedDatasource existing = existingOpt.get();
            managedDatasource.setName(existing.getName() == null ? "Default Datasource" : existing.getName());
            managedDatasource.setDbType(existing.getDbType());
            managedDatasource.setJdbcUrl(existing.getJdbcUrl());
            managedDatasource.setUsername(existing.getUsername());
            managedDatasource.setPassword(existing.getPassword());
            managedDatasource.setDriverClassName(existing.getDriverClassName());
            managedDatasource.setDefaultFlag(existing.isDefaultFlag());
            managedDatasource.setEnabled(existing.isEnabled());
            managedDatasource.setSystemPreset(existing.isSystemPreset());
        } else {
            managedDatasource.setName("Default Datasource");
            managedDatasource.setDbType(DatabaseType.Unknown.name());
            managedDatasource.setJdbcUrl("");
            managedDatasource.setUsername("");
            managedDatasource.setPassword("");
            managedDatasource.setDriverClassName("");
            managedDatasource.setDefaultFlag(true);
            managedDatasource.setEnabled(true);
            managedDatasource.setSystemPreset(true);
        }

        datasourceRepository.save(managedDatasource);
    }

    @Override
    public DatasourceResponse create(DatasourceCreateRequest request) {
        validateDatasourceRequest(request);

        ManagedDatasource managedDatasource = new ManagedDatasource();
        managedDatasource.setId(UUID.randomUUID().toString().replace("-", ""));
        managedDatasource.setName(request.getName());
        managedDatasource.setDbType(request.getDbType());
        managedDatasource.setJdbcUrl(request.getJdbcUrl());
        managedDatasource.setUsername(request.getUsername());
        managedDatasource.setPassword(request.getPassword());
        managedDatasource.setDriverClassName(request.getDriverClassName());
        managedDatasource.setDefaultFlag(request.getDefaultFlag() != null && request.getDefaultFlag());
        managedDatasource.setEnabled(request.getEnabled() != null && request.getEnabled());
        managedDatasource.setSystemPreset(false);

        if (managedDatasource.isDefaultFlag()) {
            datasourceRepository.clearDefaultFlags();
        }

        ManagedDatasource saved = datasourceRepository.save(managedDatasource);
        return toDatasourceResponse(saved);
    }

    @Override
    public List<DatasourceResponse> list() {
        List<ManagedDatasource> datasources = datasourceRepository.findAll();
        datasources.sort(Comparator.comparing(ManagedDatasource::getName));
        List<DatasourceResponse> responses = new ArrayList<>();
        for (ManagedDatasource datasource : datasources) {
            responses.add(toDatasourceResponse(datasource));
        }
        return responses;
    }

    @Override
    public DatasourceResponse get(String id) {
        Optional<ManagedDatasource> opt = datasourceRepository.findById(id);
        if (opt.isEmpty()) {
            throw new NotFoundException(ErrorCodes.DATASOURCE_NOT_FOUND, "数据源不存在: " + id);
        }
        return toDatasourceResponse(opt.get());
    }

    @Override
    public DatasourceResponse update(String id, DatasourceUpdateRequest request) {
        Optional<ManagedDatasource> existingOpt = datasourceRepository.findById(id);
        if (existingOpt.isEmpty()) {
            throw new NotFoundException(ErrorCodes.DATASOURCE_NOT_FOUND, "数据源不存在: " + id);
        }

        ManagedDatasource existing = existingOpt.get();

        if (request.getName() != null) {
            existing.setName(request.getName());
        }
        if (request.getDbType() != null) {
            existing.setDbType(request.getDbType());
        }
        if (request.getJdbcUrl() != null) {
            existing.setJdbcUrl(request.getJdbcUrl());
        }
        if (request.getUsername() != null) {
            existing.setUsername(request.getUsername());
        }
        if (request.getPassword() != null) {
            existing.setPassword(request.getPassword());
        }
        if (request.getDriverClassName() != null) {
            existing.setDriverClassName(request.getDriverClassName());
        }
        if (request.getDefaultFlag() != null && request.getDefaultFlag() != existing.isDefaultFlag()) {
            if (request.getDefaultFlag()) {
                datasourceRepository.clearDefaultFlags();
            }
            existing.setDefaultFlag(request.getDefaultFlag());
        }
        if (request.getEnabled() != null && request.getEnabled() != existing.isEnabled()) {
            existing.setEnabled(request.getEnabled());
        }

        ManagedDatasource saved = datasourceRepository.save(existing);
        return toDatasourceResponse(saved);
    }

    @Override
    public void delete(String id) {
        if (DEFAULT_ID.equals(id)) {
            throw new BadRequestException("不能删除默认数据源");
        }
        datasourceRepository.deleteById(id);
    }

    @Override
    public DatasourceTestResponse test(String id) {
        Optional<ManagedDatasource> opt = datasourceRepository.findById(id);
        if (opt.isEmpty()) {
            DatasourceTestResponse response = new DatasourceTestResponse();
            response.setSuccess(false);
            response.setMessage("数据源不存在: " + id);
            return response;
        }

        ManagedDatasource datasource = opt.get();
        DatasourceTestResponse response = new DatasourceTestResponse();

        try (java.sql.Connection connection = DataSourceBuilder.create()
                .url(datasource.getJdbcUrl())
                .username(datasource.getUsername())
                .password(datasource.getPassword())
                .driverClassName(datasource.getDriverClassName())
                .build()
                .getConnection()) {

            DatabaseInfo databaseInfo = DBServices.instance().getDatabaseInfo(connection);
            response.setSuccess(true);
            response.setMessage("连接成功");
            response.setProductName(databaseInfo.getProductName());
            response.setMajorVersion(databaseInfo.getMajorVersion());
            response.setMinorVersion(databaseInfo.getMinorVersion());

        } catch (SQLException | ServiceException ex) {
            response.setSuccess(false);
            response.setMessage("连接失败: " + ex.getMessage());
        }

        return response;
    }

    @Override
    public DataSource resolveDataSource(String datasourceId) {
        if (!StringUtils.hasText(datasourceId)) {
            return defaultDataSource;
        }
        Optional<ManagedDatasource> opt = datasourceRepository.findById(datasourceId);
        if (opt.isEmpty()) {
            return defaultDataSource;
        }
        ManagedDatasource managedDatasource = opt.get();
        return DataSourceBuilder.create()
                .url(managedDatasource.getJdbcUrl())
                .username(managedDatasource.getUsername())
                .password(managedDatasource.getPassword())
                .driverClassName(managedDatasource.getDriverClassName())
                .build();
    }

    @Override
    public DatabaseType resolveDatabaseType(String datasourceId, String explicitDatabaseType) {
        if (StringUtils.hasText(explicitDatabaseType)) {
            try {
                return DatabaseType.valueOf(explicitDatabaseType.toUpperCase());
            } catch (IllegalArgumentException ex) {
                return DatabaseType.Unknown;
            }
        }

        if (!StringUtils.hasText(datasourceId)) {
            return DatabaseType.Unknown;
        }

        Optional<ManagedDatasource> opt = datasourceRepository.findById(datasourceId);
        if (opt.isEmpty()) {
            return DatabaseType.Unknown;
        }
        String dbTypeStr = opt.get().getDbType();
        if (!StringUtils.hasText(dbTypeStr)) {
            return DatabaseType.Unknown;
        }
        try {
            return DatabaseType.valueOf(dbTypeStr.toUpperCase());
        } catch (IllegalArgumentException ex) {
            return DatabaseType.Unknown;
        }
    }

    // ========== 私有辅助方法 ==========

    private void validateDatasourceRequest(DatasourceCreateRequest request) {
        if (request == null) {
            throw new BadRequestException("请求不能为空");
        }
        if (!StringUtils.hasText(request.getName())) {
            throw new BadRequestException("数据源名称不能为空");
        }
        if (!StringUtils.hasText(request.getJdbcUrl())) {
            throw new BadRequestException("JDBC URL不能为空");
        }
        if (!StringUtils.hasText(request.getUsername())) {
            throw new BadRequestException("用户名不能为空");
        }
        if (!StringUtils.hasText(request.getPassword())) {
            throw new BadRequestException("密码不能为空");
        }
        if (!StringUtils.hasText(request.getDriverClassName())) {
            throw new BadRequestException("驱动类名不能为空");
        }
    }

    private DatasourceResponse toDatasourceResponse(ManagedDatasource datasource) {
        DatasourceResponse response = new DatasourceResponse();
        response.setId(datasource.getId());
        response.setName(datasource.getName());
        response.setDbType(datasource.getDbType());
        response.setJdbcUrl(datasource.getJdbcUrl());
        response.setUsername(datasource.getUsername());
        response.setDriverClassName(datasource.getDriverClassName());
        response.setDefaultFlag(datasource.isDefaultFlag());
        response.setEnabled(datasource.isEnabled());
        response.setSystemPreset(datasource.isSystemPreset());
        return response;
    }
}
