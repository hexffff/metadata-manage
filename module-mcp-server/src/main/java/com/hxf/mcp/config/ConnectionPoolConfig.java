package com.hxf.mcp.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.zaxxer.hikari.HikariDataSource;

/**
 * 连接池配置类
 * 为每个数据源维护独立的连接池
 */
@Slf4j
@Configuration
public class ConnectionPoolConfig {

    @Value("${datasource.pool.maximum-pool-size:20}")
    private int maximumPoolSize;

    @Value("${datasource.pool.minimum-idle:5}")
    private int minimumIdle;

    @Value("${datasource.pool.idle-timeout:300000}")
    private long idleTimeout;

    @Value("${datasource.pool.connection-timeout:20000}")
    private long connectionTimeout;

    @Value("${datasource.pool.max-lifetime:1800000}")
    private long maxLifetime;

    @Value("${datasource.url:jdbc:mysql://localhost:3306/test}")
    private String defaultUrl;

    @Value("${datasource.username:root}")
    private String defaultUsername;

    @Value("${datasource.password:}")
    private String defaultPassword;

    @Value("${datasource.driver-class-name:com.mysql.cj.jdbc.Driver}")
    private String defaultDriverClassName;

    /**
     * 数据源连接池缓存
     * Key: datasourceId
     * Value: HikariDataSource
     */
    private final Map<String, HikariDataSource> dataSourcePool = new ConcurrentHashMap<>();

    /**
     * 根据数据源配置创建连接池
     */
    public DataSource createDataSource(String datasourceId, String jdbcUrl, String username, String password, String driverClassName) {
        // 如果已存在，先关闭
        if (dataSourcePool.containsKey(datasourceId)) {
            closeDataSource(datasourceId);
        }

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(jdbcUrl);
        config.setUsername(username);
        config.setPassword(password);
        config.setDriverClassName(driverClassName);
        config.setPoolName("MCP-DS-" + datasourceId);

        // 连接池配置
        config.setMaximumPoolSize(maximumPoolSize);
        config.setMinimumIdle(minimumIdle);
        config.setIdleTimeout(idleTimeout);
        config.setConnectionTimeout(connectionTimeout);
        config.setMaxLifetime(maxLifetime);

        // 性能优化配置
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");

        HikariDataSource dataSource = new HikariDataSource(config);
        dataSourcePool.put(datasourceId, dataSource);

        log.info("Created connection pool for datasource: {}, maxPoolSize: {}", datasourceId, maximumPoolSize);
        return dataSource;
    }

    /**
     * 获取数据源
     */
    public DataSource getDataSource(String datasourceId) {
        return dataSourcePool.get(datasourceId);
    }

    /**
     * 检查数据源是否存在
     */
    public boolean hasDataSource(String datasourceId) {
        return dataSourcePool.containsKey(datasourceId);
    }

    /**
     * 关闭指定数据源
     */
    public void closeDataSource(String datasourceId) {
        HikariDataSource dataSource = dataSourcePool.remove(datasourceId);
        if (dataSource != null) {
            dataSource.close();
            log.info("Closed connection pool for datasource: {}", datasourceId);
        }
    }

    /**
     * 关闭所有数据源
     */
    public void closeAllDataSources() {
        for (Map.Entry<String, HikariDataSource> entry : dataSourcePool.entrySet()) {
            entry.getValue().close();
            log.info("Closed connection pool for datasource: {}", entry.getKey());
        }
        dataSourcePool.clear();
    }

    /**
     * 创建默认的 DataSource Bean
     */
    @Bean
    public DataSource defaultDataSource() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(defaultUrl);
        config.setUsername(defaultUsername);
        config.setPassword(defaultPassword);
        config.setDriverClassName(defaultDriverClassName);
        config.setPoolName("MCP-Default-DS");
        config.setMaximumPoolSize(maximumPoolSize);
        config.setMinimumIdle(minimumIdle);
        config.setIdleTimeout(idleTimeout);
        config.setConnectionTimeout(connectionTimeout);
        config.setMaxLifetime(maxLifetime);
        return new HikariDataSource(config);
    }

    /**
     * 创建 JdbcTemplate
     */
    @Bean
    public JdbcTemplate jdbcTemplate(javax.sql.DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }
}
