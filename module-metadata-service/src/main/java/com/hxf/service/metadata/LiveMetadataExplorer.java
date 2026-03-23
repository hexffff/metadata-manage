package com.hxf.service.metadata;

import com.hxf.api.dto.metadata.MetadataQueryRequest;
import com.hxf.lib.db.constants.RetrieveRule;
import com.hxf.lib.db.dialect.DBServices;
import com.hxf.lib.db.dialect.MetaDialect;
import com.hxf.lib.db.metamodel.Database;
import com.hxf.lib.db.metamodel.Schema;
import com.hxf.lib.db.metamodel.Table;
import com.hxf.lib.db.metamodel.UuDBException;
import com.hxf.service.datasource.DatasourceService;
import com.hxf.service.exception.BadRequestException;
import com.hxf.service.exception.ErrorCodes;
import com.hxf.service.exception.NotFoundException;
import com.hxf.service.exception.ServiceException;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Component
public class LiveMetadataExplorer {

    private static final long DEFAULT_TABLE_DETAIL_RULE = RetrieveRule.TABLE
            | RetrieveRule.COLUMN
            | RetrieveRule.PRIMARY_KEY
            | RetrieveRule.FORGIGN_KEY
            | RetrieveRule.INDEX;

    private final DatasourceService datasourceService;

    public LiveMetadataExplorer(DatasourceService datasourceService) {
        this.datasourceService = datasourceService;
    }

    public Database getMetadata(MetadataQueryRequest request) {
        MetadataQueryRequest safeRequest = request == null ? new MetadataQueryRequest() : request;
        long retrieveRule = resolveRetrieveRule(safeRequest.getInclude(), RetrieveRule.TABLE);
        return extractMetadata(datasourceService.resolveDataSource(safeRequest.getDatasourceId()), retrieveRule);
    }

    public List<Schema> getSchemas(String datasourceId) {
        Database database = extractMetadata(datasourceService.resolveDataSource(datasourceId), RetrieveRule.SCHEMA);
        return new ArrayList<>(database.getSchemas());
    }

    public List<Table> getTables(MetadataQueryRequest request) {
        MetadataQueryRequest safeRequest = request == null ? new MetadataQueryRequest() : request;
        DataSource dataSource = datasourceService.resolveDataSource(safeRequest.getDatasourceId());
        long retrieveRule = ensureContainsTable(resolveRetrieveRule(safeRequest.getInclude(), RetrieveRule.TABLE));
        try (Connection connection = dataSource.getConnection()) {
            MetaDialect metaDialect = lookupMetaDialect(connection);
            Collection<Table> tables = StringUtils.hasText(safeRequest.getSchemaName())
                    ? metaDialect.getTables(connection, safeRequest.getSchemaName(), retrieveRule)
                    : metaDialect.getTables(connection, retrieveRule);
            return filterTables(tables, safeRequest.getKeyword());
        } catch (SQLException | UuDBException ex) {
            throw new ServiceException(ErrorCodes.METADATA_QUERY_FAILED, "查询表列表失败", ex);
        }
    }

    public Table getTable(String datasourceId, String schemaName, String tableName, String include) {
        if (!StringUtils.hasText(tableName)) {
            throw new BadRequestException("表名不能为空");
        }
        long retrieveRule = ensureContainsTable(resolveRetrieveRule(include, DEFAULT_TABLE_DETAIL_RULE));
        return loadTable(datasourceService.resolveDataSource(datasourceId), schemaName, tableName, retrieveRule);
    }

    private Database extractMetadata(DataSource dataSource, long retrieveRule) {
        try (Connection connection = dataSource.getConnection()) {
            MetaDialect metaDialect = lookupMetaDialect(connection);
            return metaDialect.getDatabase(connection, retrieveRule);
        } catch (SQLException | UuDBException ex) {
            throw new ServiceException(ErrorCodes.METADATA_QUERY_FAILED, "提取数据库元数据失败", ex);
        }
    }

    private Table loadTable(DataSource dataSource, String schemaName, String tableName, long retrieveRule) {
        try (Connection connection = dataSource.getConnection()) {
            MetaDialect metaDialect = lookupMetaDialect(connection);
            Table table = StringUtils.hasText(schemaName)
                    ? metaDialect.getTable(connection, schemaName, tableName, retrieveRule)
                    : metaDialect.getTable(connection, tableName, retrieveRule);
            if (table == null) {
                throw new NotFoundException(ErrorCodes.METADATA_QUERY_FAILED, "表不存在: " + tableName);
            }
            return table;
        } catch (SQLException | UuDBException ex) {
            throw new ServiceException(ErrorCodes.METADATA_QUERY_FAILED, "查询表元数据失败", ex);
        }
    }

    private MetaDialect lookupMetaDialect(Connection connection) throws UuDBException {
        try {
            MetaDialect metaDialect = DBServices.instance().lookup(connection, MetaDialect.class);
            if (metaDialect == null) {
                throw new ServiceException(ErrorCodes.DIALECT_NOT_FOUND, "未找到匹配的元数据方言");
            }
            return metaDialect;
        } catch (ServiceException ex) {
            throw ex;
        } catch (Throwable ex) {
            throw new ServiceException(ErrorCodes.DIALECT_NOT_FOUND, "元数据方言加载失败", ex);
        }
    }

    private List<Table> filterTables(Collection<Table> tables, String keyword) {
        List<Table> results = new ArrayList<>(tables);
        if (!StringUtils.hasText(keyword)) {
            return results;
        }
        String normalizedKeyword = keyword.toLowerCase(Locale.ROOT);
        return results.stream()
                .filter(table -> {
                    String text = (table.getName() == null ? "" : table.getName()) + " "
                            + (table.getTableRemark() == null ? "" : table.getTableRemark());
                    return text.toLowerCase(Locale.ROOT).contains(normalizedKeyword);
                })
                .collect(Collectors.toList());
    }

    private long resolveRetrieveRule(String include, long defaultRule) {
        if (!StringUtils.hasText(include)) {
            return defaultRule;
        }
        long retrieveRule = 0L;
        for (String item : include.split(",")) {
            String normalized = item.trim().toLowerCase(Locale.ROOT);
            switch (normalized) {
                case "all":
                    retrieveRule = RetrieveRule.ALL;
                    break;
                case "schema":
                case "schemas":
                    retrieveRule |= RetrieveRule.SCHEMA;
                    break;
                case "table":
                case "tables":
                    retrieveRule |= RetrieveRule.TABLE;
                    break;
                case "view":
                case "views":
                    retrieveRule |= RetrieveRule.VIEW;
                    break;
                case "column":
                case "columns":
                    retrieveRule |= RetrieveRule.COLUMN;
                    break;
                case "primarykey":
                case "primarykeys":
                case "primary-key":
                    retrieveRule |= RetrieveRule.PRIMARY_KEY;
                    break;
                case "foreignkey":
                case "foreignkeys":
                case "foreign-key":
                case "foreign-keys":
                    retrieveRule |= RetrieveRule.FORGIGN_KEY;
                    break;
                case "index":
                case "indexes":
                case "indices":
                    retrieveRule |= RetrieveRule.INDEX;
                    break;
                case "constraint":
                case "constraints":
                    retrieveRule |= RetrieveRule.CONSTRAINT;
                    break;
                case "remark":
                case "remarks":
                    retrieveRule |= RetrieveRule.REMARK;
                    break;
                default:
                    break;
            }
        }
        if (retrieveRule == 0L) {
            return defaultRule;
        }
        return ensureDependencies(retrieveRule);
    }

    private long ensureDependencies(long retrieveRule) {
        if ((retrieveRule & RetrieveRule.ALL) == RetrieveRule.ALL) {
            return retrieveRule;
        }
        long detailedBits = RetrieveRule.COLUMN | RetrieveRule.PRIMARY_KEY | RetrieveRule.FORGIGN_KEY
                | RetrieveRule.INDEX | RetrieveRule.CONSTRAINT | RetrieveRule.REMARK;
        if ((retrieveRule & detailedBits) != 0) {
            retrieveRule |= RetrieveRule.TABLE;
        }
        return retrieveRule;
    }

    private long ensureContainsTable(long retrieveRule) {
        if ((retrieveRule & RetrieveRule.ALL) == RetrieveRule.ALL) {
            return retrieveRule;
        }
        return retrieveRule | RetrieveRule.TABLE;
    }
}
