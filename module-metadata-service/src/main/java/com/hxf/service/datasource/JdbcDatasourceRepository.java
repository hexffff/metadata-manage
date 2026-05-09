package com.hxf.service.datasource;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 数据源 Repository JDBC 实现
 */
@Repository
public class JdbcDatasourceRepository implements DatasourceRepository {

    private final JdbcTemplate jdbcTemplate;
    private final Map<String, ManagedDatasource> datasourceCache = new ConcurrentHashMap<>();

    public JdbcDatasourceRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public ManagedDatasource save(ManagedDatasource datasource) {
        // 检查是否存在
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(1) FROM mm_datasource WHERE id = ?",
                Integer.class,
                datasource.getId()
        );

        if (count != null && count > 0) {
            // 更新
            jdbcTemplate.update(
                    "UPDATE mm_datasource SET name = ?, db_type = ?, jdbc_url = ?, username = ?, " +
                    "password = ?, driver_class_name = ?, default_flag = ?, enabled = ?, system_preset = ? WHERE id = ?",
                    datasource.getName(),
                    datasource.getDbType(),
                    datasource.getJdbcUrl(),
                    datasource.getUsername(),
                    datasource.getPassword(),
                    datasource.getDriverClassName(),
                    datasource.isDefaultFlag() ? 1 : 0,
                    datasource.isEnabled() ? 1 : 0,
                    datasource.isSystemPreset() ? 1 : 0,
                    datasource.getId()
            );
        } else {
            // 插入
            jdbcTemplate.update(
                    "INSERT INTO mm_datasource (id, name, db_type, jdbc_url, username, password, " +
                    "driver_class_name, default_flag, enabled, system_preset) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    datasource.getId(),
                    datasource.getName(),
                    datasource.getDbType(),
                    datasource.getJdbcUrl(),
                    datasource.getUsername(),
                    datasource.getPassword(),
                    datasource.getDriverClassName(),
                    datasource.isDefaultFlag() ? 1 : 0,
                    datasource.isEnabled() ? 1 : 0,
                    datasource.isSystemPreset() ? 1 : 0
            );
        }

        // 更新缓存
        datasourceCache.put(datasource.getId(), datasource);
        return datasource;
    }

    @Override
    public Optional<ManagedDatasource> findById(String id) {
        if (datasourceCache.isEmpty()) {
            refreshCache();
        }
        return Optional.ofNullable(datasourceCache.get(id));
    }

    @Override
    public List<ManagedDatasource> findAll() {
        if (datasourceCache.isEmpty()) {
            refreshCache();
        }
        return new ArrayList<>(datasourceCache.values());
    }

    @Override
    public void deleteById(String id) {
        jdbcTemplate.update("DELETE FROM mm_datasource WHERE id = ?", id);
        datasourceCache.remove(id);
    }

    @Override
    public void clearDefaultFlags() {
        jdbcTemplate.update("UPDATE mm_datasource SET default_flag = 0 WHERE default_flag = 1");
        // 更新缓存
        datasourceCache.values().forEach(ds -> ds.setDefaultFlag(false));
    }

    @Override
    public boolean hasAnyDefault() {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(1) FROM mm_datasource WHERE default_flag = 1",
                Integer.class
        );
        return count != null && count > 0;
    }

    @Override
    public void setAsDefault(String id) {
        jdbcTemplate.update("UPDATE mm_datasource SET default_flag = 1, enabled = 1 WHERE id = ?", id);
        // 更新缓存
        ManagedDatasource ds = datasourceCache.get(id);
        if (ds != null) {
            ds.setDefaultFlag(true);
            ds.setEnabled(true);
        }
    }

    @Override
    public List<ManagedDatasource> refreshCache() {
        List<ManagedDatasource> records = jdbcTemplate.query(
                "SELECT id, name, db_type, jdbc_url, username, password, driver_class_name, " +
                "default_flag, enabled, system_preset FROM mm_datasource",
                new ManagedDatasourceRowMapper()
        );

        datasourceCache.clear();
        for (ManagedDatasource record : records) {
            datasourceCache.put(record.getId(), record);
        }

        return records;
    }

    /**
     * RowMapper for ManagedDatasource
     */
    private static class ManagedDatasourceRowMapper implements RowMapper<ManagedDatasource> {
        @Override
        public ManagedDatasource mapRow(ResultSet rs, int rowNum) throws SQLException {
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
}
