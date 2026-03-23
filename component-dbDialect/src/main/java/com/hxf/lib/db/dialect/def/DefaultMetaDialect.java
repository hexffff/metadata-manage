package com.hxf.lib.db.dialect.def;

import com.hxf.lib.db.constants.RetrieveRule;
import com.hxf.lib.db.constants.SearchableType;
import com.hxf.lib.db.constants.TableType;
import com.hxf.lib.db.dialect.MetaDialect;
import com.hxf.lib.db.dialect.util.ExecuteRunner;
import com.hxf.lib.db.dialect.util.TypeResolver;
import com.hxf.lib.db.metamodel.*;
import com.hxf.lib.db.util.MetadataResultSet;
import org.apache.commons.dbutils.DbUtils;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.ResultSetHandler;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.util.StopWatch;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author yd
 * @milestone 2013年10月19日
 */
public abstract class DefaultMetaDialect implements MetaDialect {

    private static Log logger = LogFactory.getLog(DefaultMetaDialect.class);
    protected TypeResolver typeResolver;
    protected final DatabaseInfo databaseInfo;
    protected final Map<String, List<ColumnDataType>> columnDataTypeMap = new HashMap<String, List<ColumnDataType>>();
    protected final Map<Integer, List<ColumnDataType>> jdbcTypeMap = new HashMap<Integer, List<ColumnDataType>>();
    protected final List<ColumnDataType> jdbcTypes = new ArrayList<ColumnDataType>();
    protected final List<String> keywords = new ArrayList<String>();
    protected Map<String, SystemFunction> systemFunctions;
    protected final Map<String, String> schemaInfomations = new HashMap<String, String>();

    protected DefaultMetaDialect() {
        databaseInfo = resolveDatabaseInfo();
        try {
            typeResolver = new TypeResolver(getJdbcTypeFileName(), getJava2JdbcFileName(), getJdbc2JavaFileName());
        } catch (IOException ex) {
        }
    }

    protected abstract String getSchemaInfomationFileName();

    protected abstract String getJdbcTypeFileName();

    protected abstract String getJava2JdbcFileName();

    protected abstract String getJdbc2JavaFileName();

    protected abstract String getKeywordsFileName();

    protected abstract String getSystemFunctionsFileName();

    protected abstract DatabaseInfo resolveDatabaseInfo();

    @Override
    public char openQuote() {
        return '"';
    }

    @Override
    public char closeQuote() {
        return '"';
    }

    @Override
    public String quote(String name) {
        if (name == null) {
            return null;
        }
        if (name.charAt(0) != openQuote() || name.charAt(name.length() - 1) != closeQuote()) {
            name = openQuote() + name + closeQuote();
        }
        return name;
    }

    @Override
    public String quote(final String name, boolean quote) {
        if (quote) {
            return quote(name);
        }
        return name;
    }

    @Override
    public String unquote(String name) {
        if (name == null || name.length() < 2) {
            return name;
        }

        if (name.charAt(0) == openQuote() && name.charAt(name.length() - 1) == closeQuote()) {
            name = name.substring(1, name.length() - 1);
        }
        return name;
    }

    @Override
    public boolean equal(String aName, String bName) throws UuDBException {
        if (aName == null && bName == null) {
            return true;
        } else if (aName == null || bName == null) {
            return false;
        }
        aName = unquote(aName);
        bName = unquote(bName);
        return aName.equals(bName);
    }

    @Override
    public String getInformationSchemaSQL(String key) {
        return schemaInfomations.get(key);
    }

    @Override
    public String getDefaultCatalog(final Connection conn) throws UuDBException {
        return null;
    }

    @Override
    public void setDefaultCatalog(final Connection conn,
                                  final String catalogName) throws UuDBException {
    }

    @Override
    public Schema getDefaultSchema(Connection conn) throws UuDBException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String getDefaultSchemaName(final Connection conn) throws UuDBException {
        Schema schema = getDefaultSchema(conn);
        if (schema != null) {
            return schema.getName();
        }
        return null;
    }

    @Override
    public void setDefaultSchema(Connection conn, String name) throws UuDBException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public DatabaseInfo getDatabaseInfo() {
        return databaseInfo;
    }

    protected Properties getConfigProperties() throws UuDBException {
        Properties properties = new Properties();
        try {
            InputStream inputStream = DefaultMetaDialect.class.getResourceAsStream(getSchemaInfomationFileName());
            if (inputStream != null) {
                properties.load(inputStream);
            }
        } catch (IOException ex) {
            throw new UuDBException(ex, "");
        }

        return properties;
    }

    @Override
    public DatabaseInfo getDatabaseInfo(final Connection conn) throws UuDBException {
        DatabaseInfoRetriever infoRetriever = new DatabaseInfoRetriever(conn);
        return infoRetriever.retrieveDatabaseInfo();
    }

    @Override
    public JdbcDriverInfo getJdbcDriverInfo(final Connection conn) throws UuDBException {
        DatabaseInfoRetriever infoRetriever = new DatabaseInfoRetriever(conn);
        return infoRetriever.retrieveJdbcDriverInfo();
    }

    @Override
    public Database getDatabase(final Connection conn) throws UuDBException {
        final Database database = new Database(getUserName(conn));
        database.setDatabaseInfo(getDatabaseInfo(conn));
        database.setJdbcDriverInfo(getJdbcDriverInfo(conn));
        return database;
    }

    @Override
    public Database getDatabase(final Connection conn, long retrieveRule) throws UuDBException {
        final Database database = new Database(getUserName(conn));
        database.setDatabaseInfo(getDatabaseInfo(conn));
        database.setJdbcDriverInfo(getJdbcDriverInfo(conn));
        if (retrieveRule > RetrieveRule.DEFAULT) {
            retrieveRule |= RetrieveRule.SCHEMA;
        } else {
            return database;
        }
        Collection<Schema> schemas = getSchemas(conn, retrieveRule);
        database.addSchemas(schemas);
        for (Schema schema : schemas) {

            if (RetrieveRule.TABLE == (retrieveRule & RetrieveRule.TABLE)) {
                Collection<Table> tables = getTables(conn, schema, retrieveRule);
                database.addTables(tables);
            }

            if (RetrieveRule.VIEW == (retrieveRule & RetrieveRule.VIEW)) {
                Collection<View> views = getViews(conn, schema, retrieveRule);
                database.addViews(views);
            }

            if (RetrieveRule.PROCEDURE == (retrieveRule & RetrieveRule.PROCEDURE)) {
                RoutineRetriever routineRetriever = new RoutineRetriever(conn);
                Collection<Procedure> procedures = routineRetriever.retrieveProcedures(schema.getCatalogName(),
                        schema.getName(), "*", retrieveRule);
                database.addProcedures(procedures);
            }

            if (RetrieveRule.FUNCTION == (retrieveRule & RetrieveRule.FUNCTION)) {
                RoutineRetriever routineRetriever = new RoutineRetriever(conn);
                Collection<Function> functions = routineRetriever.retrieveFunctions(schema.getCatalogName(),
                        schema.getName(), "*", retrieveRule);
                database.addFunctions(functions);
            }

            if (RetrieveRule.SEQUENCE == (retrieveRule & RetrieveRule.SEQUENCE)) {
                Collection<Sequence> sequences = getSequences(conn, schema);
                database.addSequences(sequences);
            }
        }

        return database;
    }

    @Override
    public Collection<String> getCatalogs(final Connection conn, String catalogPatternName, final long retrieveRule)
            throws UuDBException {
        final List<String> catalogs = new ArrayList<String>();
        boolean supportCatalog = supportCatalog();
        boolean quoted = RetrieveRule.QUOTED == (RetrieveRule.QUOTED & retrieveRule);
        boolean regex = RetrieveRule.REGEX == (RetrieveRule.REGEX & retrieveRule);
        boolean all = false;
        catalogPatternName = unquote(catalogPatternName);
        Pattern pattern = null;
        if (catalogPatternName == null || catalogPatternName.isEmpty()) {
            all = true;
        } else if (regex) {
            pattern = Pattern.compile(catalogPatternName);
            catalogPatternName = null;
        } else {
            catalogPatternName = unquote(catalogPatternName);
        }
        if (supportCatalog) {
            try {
                ResultSet rs = conn.getMetaData().getCatalogs();
                while (rs.next()) {
                    final String catalog = rs.getString(1);
                    if (all) {
                    } else if (regex) {
                        Matcher matcher = pattern.matcher(catalog);
                        if (!matcher.matches()) {
                            continue;
                        }
                    } else {
                        if (!catalogPatternName.equals(catalog)) {
                            continue;
                        }
                    }
                    catalogs.add(quote(catalog, quoted));
                }
            } catch (SQLException ex) {
                throw new UuDBException(ex, "");
            }
        }
        return catalogs;
    }

    @Override
    public Collection<String> getCatalogs(final Connection conn, final String catalogName) throws UuDBException {
        return getCatalogs(conn, catalogName, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<String> getCatalogs(final Connection conn) throws UuDBException {
        return getCatalogs(conn, null, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<Schema> getSchemas(final Connection conn, String catalogName, String schemaPatternName,
                                         final long retrieveRule) throws UuDBException {

        List<Schema> schemaRefs = new ArrayList<Schema>();

        boolean quoted = RetrieveRule.QUOTED == (RetrieveRule.QUOTED & retrieveRule);
        boolean regex = RetrieveRule.REGEX == (RetrieveRule.REGEX & retrieveRule);
        boolean all = false;
        Pattern pattern = null;
        boolean supportsSchema = supportSchema();
        boolean supportsCatalog = supportCatalog();

        if (!supportsCatalog) {
            catalogName = null;
        }
        if (schemaPatternName == null || schemaPatternName.isEmpty()) {
            all = true;
        } else {
            schemaPatternName = unquote(schemaPatternName);
            if (regex) {
                pattern = Pattern.compile(schemaPatternName);
            }
        }

        if (supportsSchema) {
            MetadataResultSet results = null;
            try {
                results = new MetadataResultSet(conn.getMetaData().getSchemas());
                while (results.next()) {
                    final String schemaName = results.getString("TABLE_SCHEM");
                    if (all) {
                    } else if (regex) {
                        Matcher matcher = pattern.matcher(schemaName);
                        if (!matcher.matches()) {
                            continue;
                        }
                    } else {
                        if (!schemaPatternName.equals(schemaName)) {
                            continue;
                        }
                    }
                    if (supportsCatalog) {
                        // final String cataName =
                        // quote(results.getString("TABLE_CATALOG"), quoted);
                        catalogName = unquote(catalogName);
                        final String cataName = results.getString("TABLE_CATALOG");
                        if (catalogName == null || cataName.equals(catalogName)) {
                            schemaRefs.add(new Schema(quote(cataName, quoted), quote(schemaName, quoted)));
                        }
                    } else {
                        schemaRefs.add(new Schema(null, quote(schemaName, quoted)));
                    }
                }
            } catch (final SQLException ex) {
                throw new UuDBException(ex, "");
            } finally {
                try {
                    if (results != null)
                        results.close();
                } catch (SQLException ex) {
                }
            }
        }
        return schemaRefs;
    }

    @Override
    public Collection<Schema> getSchemas(final Connection conn, final String catalogName, final long retrieveRule)
            throws UuDBException {
        return getSchemas(conn, catalogName, null, retrieveRule);
    }

    @Override
    public Collection<Schema> getSchemas(final Connection conn, final String catalogName) throws UuDBException {
        return getSchemas(conn, catalogName, null, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<Schema> getSchemas(final Connection conn, final long retrieveRule) throws UuDBException {
        return getSchemas(conn, getDefaultCatalog(conn), null, retrieveRule);
    }

    @Override
    public Collection<Schema> getSchemas(final Connection conn) throws UuDBException {
        return getSchemas(conn, getDefaultCatalog(conn), null, RetrieveRule.DEFAULT);
    }

    /*
     * 经oracle
     * jdbc驱动源代码分析可知，对应oracle：schemaName，tablePatternName都可以应用like子句指定的表达式
     * select * from all_objects t WHERE o.owner LIKE :1 ESCAPE '/' AND
     * o.object_name LIKE :2 ESCAPE '/'
     */
    @Override
    public synchronized Collection<Table> getTables(final Connection conn, final String catalogName,
                                                    final String schemaName, final String tablePatternName, final long retrieveRule) throws UuDBException {

        TableRetriever tableRetriever = new TableRetriever(conn, this);
        Long startTime1 = System.currentTimeMillis();
        Collection<Table> tables = tableRetriever.retrieveTables(catalogName, schemaName, tablePatternName,
                Collections.singleton(TableType.table), retrieveRule);
        Long startTime2 = System.currentTimeMillis();
        logger.debug("getTables ..." + (startTime2 - startTime1) / 1000 + "s");
        if (RetrieveRule.COLUMN == (retrieveRule & RetrieveRule.COLUMN)) {
            for (Table table : tables) {
                Collection<Column> columns = tableRetriever.retrieveColumns(table, retrieveRule);
                if (RetrieveRule.PRIMARY_KEY == (retrieveRule & RetrieveRule.PRIMARY_KEY)) {
                    tableRetriever.retrievePrimaryKey(table, retrieveRule);
                }
            }
        }
        Long startTime3 = System.currentTimeMillis();
        logger.debug("COLUMN、PRIMARY_KEY..." + (startTime3 - startTime2) / 1000 + "s");
        if (RetrieveRule.INDEX == (retrieveRule & RetrieveRule.INDEX)) {
            for (Table table : tables) {
                Collection<Index> indices = tableRetriever.retrieveIndices(table, null, false, retrieveRule);
            }
        }
        Long startTime4 = System.currentTimeMillis();
        logger.debug("INDEX..." + (startTime4 - startTime3) / 1000 + "s");
        /*
         * if (RetrieveRule.FORGIGN_KEY == (retrieveRule &
         * RetrieveRule.FORGIGN_KEY)) { for (Table table : tables) { try {
         * NamedObjectList<ForeignKey> foreignKeys =
         * tableRetriever.retrieveForeignKeys(table, retrieveRule); }catch
         * (Exception e){ System.out.println(e); }
         *
         * } }
         */
        Long startTime5 = System.currentTimeMillis();
        logger.debug("FORGIGN_KEY..." + (startTime5 - startTime4) / 1000 + "s");
        /*
         * if (RetrieveRule.CONSTRAINT == (retrieveRule &
         * RetrieveRule.CONSTRAINT)) { for (Table table : tables) {
         * NamedObjectList<ForeignKey> foreignKeys =
         * tableRetriever.retrieveForeignKeys(table, retrieveRule); } }
         */

        return tables;
    }

    /**
     * @param conn
     * @param schemaName
     * @param retrieveRule
     * @return
     * @throws UuDBException Collection
     *                       <Table>
     * @Description: 查询表信息(列 、 外键 、 主键统一查询后根据
     *schema与表名匹配)支持(mppdb 、 postgresql 、 gaussdb200)
     * @Title: getTablesOfSchema
     * @author: huafu.su
     * @date: 2020年5月29日 上午11:25:42
     */
    @Override
    public Collection<Table> getTablesOfSchema(final Connection conn, final String schemaName, final long retrieveRule)
            throws UuDBException {
        return getTablesOfSchema(conn, getDefaultCatalog(conn), schemaName, null, retrieveRule);
    }

    /**
     * @param conn
     * @param catalogName
     * @param schemaName
     * @param tablePatternName
     * @param retrieveRule
     * @return
     * @throws UuDBException Collection
     *                       <Table>
     * @Description: 查询表信息，列、外键、主键统一查询后根据 schema与表名匹配
     * @Title: getTablesOfSchema
     * @author: huafu.su
     * @date: 2020年5月29日 上午11:39:51
     */
    private synchronized Collection<Table> getTablesOfSchema(final Connection conn, final String catalogName,
                                                             final String schemaName, final String tablePatternName, final long retrieveRule) throws UuDBException {
        TableRetriever tableRetriever = new TableRetriever(conn, this);
        StopWatch sw = new StopWatch();
        sw.start("Table");
        Collection<Table> tables = tableRetriever.retrieveTables(catalogName, schemaName, tablePatternName,
                Collections.singleton(TableType.table), retrieveRule);
        sw.stop();
        if ((RetrieveRule.COLUMN == (retrieveRule & RetrieveRule.COLUMN))
                || (RetrieveRule.INDEX == (retrieveRule & RetrieveRule.INDEX))
                || (RetrieveRule.FORGIGN_KEY == (retrieveRule & RetrieveRule.FORGIGN_KEY))) {
            Table tableTemp = null;
            Map<String, Table> tableMap = new LinkedHashMap<>(tables.size());
            for (Table table : tables) {
                if (tableTemp == null) {
                    tableTemp = table;
                }
                String key = table.getSchema().getCatalogName() + "_" + table.getSchema().getName() + "_"
                        + table.getName();
                tableMap.put(key, table);
            }
            if (RetrieveRule.COLUMN == (retrieveRule & RetrieveRule.COLUMN)) {
                logger.debug("--------COLUMN--------------");
                sw.start("Columns");
                tableRetriever.retrieveColumnsOfAll(tableMap, tableTemp, retrieveRule);
                sw.stop();
            }
            if (RetrieveRule.PRIMARY_KEY == (retrieveRule & RetrieveRule.PRIMARY_KEY)) {
                logger.debug("--------PRIMARY_KEY--------------");
                sw.start("PRIMARY_KEY");
                tableRetriever.retrievePrimaryKeyOfAll(tableMap, tableTemp, retrieveRule);
                sw.stop();
            }
            if (RetrieveRule.FORGIGN_KEY == (retrieveRule & RetrieveRule.FORGIGN_KEY)) {
                logger.debug("--------FORGIGN_KEY--------------");
                sw.start("FORGIGN_KEY");
                tableRetriever.retrieveForeignKeyOfAll(tableMap, tableTemp, retrieveRule);
                sw.stop();
            }
            if (RetrieveRule.INDEX == (retrieveRule & RetrieveRule.INDEX)) {
                logger.debug("--------INDEX--------------");
                sw.start("INDEX");
                for (Table table : tables) {
                    tableRetriever.retrieveIndices(table, null, false, retrieveRule);
                }
                sw.stop();
            }
        }
        logger.debug("查询时间：" + sw.prettyPrint());
        logger.debug("查询总时间：" + sw.getTotalTimeMillis());
        return tables;
    }

    @Override
    public Collection<Table> getTables(final Connection conn, final String catalogName, final String schemaName,
                                       final long retrieveRule) throws UuDBException {
        return getTables(conn, catalogName, schemaName, null, retrieveRule);
    }

    @Override
    public Collection<Table> getTables(final Connection conn, final String schemaName, final long retrieveRule)
            throws UuDBException {
        return getTables(conn, getDefaultCatalog(conn), schemaName, null, retrieveRule);
    }

    @Override
    public Collection<Table> getTables(final Connection conn, final long retrieveRule) throws UuDBException {
        return getTables(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), null, retrieveRule);
    }

    @Override
    public Collection<Table> getTables(final Connection conn, final String catalogName, final String schemaName)
            throws UuDBException {
        return getTables(conn, catalogName, schemaName, null, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<Table> getTables(final Connection conn, final String schemaName) throws UuDBException {
        return getTables(conn, getDefaultCatalog(conn), schemaName, null, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<Table> getTables(final Connection conn) throws UuDBException {
        return getTables(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), null, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<Table> getTables(final Connection conn, final Schema schema, final String tableName,
                                       final long retrieveRule) throws UuDBException {
        return getTables(conn, schema.getCatalogName(), schema.getName(), tableName, retrieveRule);
    }

    @Override
    public Collection<Table> getTables(final Connection conn, final Schema schema, final String tableName)
            throws UuDBException {
        return getTables(conn, schema.getCatalogName(), schema.getName(), tableName, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<Table> getTables(final Connection conn, final Schema schema, final long retrieveRule)
            throws UuDBException {
        return getTables(conn, schema.getCatalogName(), schema.getName(), null, retrieveRule);
    }

    @Override
    public Collection<Table> getTables(final Connection conn, final Schema schema) throws UuDBException {
        return getTables(conn, schema.getCatalogName(), schema.getName(), null, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<View> getViews(final Connection conn, final String catalogName, final String schemaName,
                                     final String viewPatternName, final long retrieveRule) throws UuDBException {

        TableRetriever tableRetriever = new TableRetriever(conn, this);
        Collection<View> views = tableRetriever.retrieveViews(catalogName, schemaName, viewPatternName, retrieveRule);
        if (RetrieveRule.COLUMN == (retrieveRule & RetrieveRule.COLUMN)) {
            for (View table : views) {
                Collection<Column> columns = tableRetriever.retrieveColumns(table, retrieveRule);
            }
        }
        return views;
    }

    @Override
    public Collection<View> getViews(final Connection conn, final String catalogName, final String schemaName,
                                     final long retrieveRule) throws UuDBException {
        return getViews(conn, catalogName, schemaName, null, retrieveRule);
    }

    @Override
    public Collection<View> getViews(final Connection conn, final String schemaName, final long retrieveRule)
            throws UuDBException {
        return getViews(conn, getDefaultCatalog(conn), schemaName, null, retrieveRule);
    }

    @Override
    public Collection<View> getViews(final Connection conn, final long retrieveRule) throws UuDBException {
        return getViews(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), null, retrieveRule);
    }

    @Override
    public Collection<View> getViews(final Connection conn, final String catalogName, final String schemaName)
            throws UuDBException {
        return getViews(conn, catalogName, schemaName, null, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<View> getViews(final Connection conn, final String schemaName) throws UuDBException {
        return getViews(conn, getDefaultCatalog(conn), schemaName, null, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<View> getViews(final Connection conn) throws UuDBException {
        return getViews(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), null, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<View> getViews(final Connection conn, final Schema schema, final String viewName,
                                     final long retrieveRule) throws UuDBException {
        return getViews(conn, schema.getCatalogName(), schema.getName(), null, retrieveRule);
    }

    @Override
    public Collection<View> getViews(final Connection conn, final Schema schema, final String viewName)
            throws UuDBException {
        return getViews(conn, schema.getCatalogName(), schema.getName(), viewName, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<View> getViews(final Connection conn, final Schema schema, final long retrieveRule)
            throws UuDBException {
        return getViews(conn, schema.getCatalogName(), schema.getName(), null, retrieveRule);
    }

    @Override
    public Collection<View> getViews(final Connection conn, final Schema schema) throws UuDBException {
        return getViews(conn, schema.getCatalogName(), schema.getName(), null, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<Index> getTableIndices(final Connection conn, String catalogName, String schemaName,
                                             String tableName, String indexPatternName, final long retrieveRule) throws UuDBException {
        boolean quoted = RetrieveRule.QUOTED == (RetrieveRule.QUOTED & retrieveRule);

        catalogName = quote(unquote(catalogName), quoted);
        schemaName = quote(unquote(schemaName), quoted);
        tableName = quote(unquote(tableName), quoted);

        final Schema schema = new Schema(catalogName, schemaName);
        final Table table = new Table(schema, tableName);

        TableRetriever tableRetriever = new TableRetriever(conn, this);
        tableRetriever.retrieveIndices(table, indexPatternName, false, retrieveRule);

        return table.getIndices();
    }

    @Override
    public Collection<Index> getTableIndices(final Connection conn, final String catalogName, final String schemaName,
                                             final String tableName, final long retrieveRule) throws UuDBException {
        return getTableIndices(conn, catalogName, schemaName, tableName, null, retrieveRule);
    }

    @Override
    public Collection<Index> getTableIndices(final Connection conn, final String schemaName, final String tableName,
                                             final long retrieveRule) throws UuDBException {
        return getTableIndices(conn, getDefaultCatalog(conn), schemaName, tableName, null, retrieveRule);
    }

    @Override
    public Collection<Index> getTableIndices(final Connection conn, final String tableName, final long retrieveRule)
            throws UuDBException {
        return getTableIndices(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), tableName, null,
                retrieveRule);
    }

    @Override
    public Collection<Index> getTableIndices(final Connection conn, final String catalogName, final String schemaName,
                                             final String tableName) throws UuDBException {
        return getTableIndices(conn, catalogName, schemaName, tableName, null, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<Index> getTableIndices(final Connection conn, final String schemaName, final String tableName)
            throws UuDBException {
        return getTableIndices(conn, getDefaultCatalog(conn), schemaName, tableName, null, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<Index> getTableIndices(final Connection conn, final String tableName) throws UuDBException {
        return getTableIndices(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), tableName, null,
                RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<Index> getTableIndices(final Connection conn, final Schema schema, final String tableName,
                                             final String indexName, final long retrieveRule) throws UuDBException {
        return getTableIndices(conn, schema.getCatalogName(), schema.getName(), tableName, indexName, retrieveRule);
    }

    @Override
    public Collection<Index> getTableIndices(final Connection conn, final Schema schema, final String tableName,
                                             final String indexName) throws UuDBException {
        return getTableIndices(conn, schema.getCatalogName(), schema.getName(), tableName, indexName,
                RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<Index> getTableIndices(final Connection conn, final Schema schema, final String tableName)
            throws UuDBException {
        return getTableIndices(conn, schema.getCatalogName(), schema.getName(), tableName, null, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<Index> getTableIndices(final Connection conn, final Table table, final long retrieveRule)
            throws UuDBException {
        Schema schema = table.getSchema();
        String catalogName, schemaName;
        if (schema == null) {
            catalogName = getDefaultCatalog(conn);
            schemaName = getDefaultSchemaName(conn);
        } else {
            catalogName = schema.getCatalogName();
            schemaName = schema.getName();
        }

        return getTableIndices(conn, catalogName, schemaName, table.getName(), null, retrieveRule);
    }

    @Override
    public Collection<Index> getTableIndices(final Connection conn, final Table table, final String indexPatternName,
                                             final long retrieveRule) throws UuDBException {
        Schema schema = table.getSchema();
        String catalogName, schemaName;
        if (schema == null) {
            catalogName = getDefaultCatalog(conn);
            schemaName = getDefaultSchemaName(conn);
        } else {
            catalogName = schema.getCatalogName();
            schemaName = schema.getName();
        }

        return getTableIndices(conn, catalogName, schemaName, table.getName(), indexPatternName, retrieveRule);
    }

    @Override
    public Collection<Index> getTableIndices(final Connection conn, final Table table) throws UuDBException {
        Schema schema = table.getSchema();
        String catalogName, schemaName;
        if (schema == null) {
            catalogName = getDefaultCatalog(conn);
            schemaName = getDefaultSchemaName(conn);
        } else {
            catalogName = schema.getCatalogName();
            schemaName = schema.getName();
        }

        return getTableIndices(conn, catalogName, schemaName, table.getName(), null, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<Index> getIndices(final Connection conn, final String catalogName, final String schemaName,
                                        final String indexPatternName, final long retrieveRule) throws UuDBException {
        List<Index> indices = new ArrayList<Index>();
        Collection<Table> tables = getTables(conn, catalogName, schemaName, retrieveRule);
        for (Table table : tables) {
            indices.addAll(getTableIndices(conn, table, indexPatternName, retrieveRule));
        }
        return indices;
    }

    @Override
    public Collection<Index> getIndices(final Connection conn, final String catalogName, final String schemaName,
                                        final long retrieveRule) throws UuDBException {
        return getIndices(conn, catalogName, schemaName, null, retrieveRule);
    }

    @Override
    public Collection<Index> getIndices(final Connection conn, final String schemaName, final long retrieveRule)
            throws UuDBException {
        return getIndices(conn, getDefaultCatalog(conn), schemaName, null, retrieveRule);
    }

    @Override
    public Collection<Index> getIndices(final Connection conn, final long retrieveRule) throws UuDBException {
        return getIndices(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), null, retrieveRule);
    }

    @Override
    public Collection<Index> getIndices(final Connection conn, final String catalogName, final String schemaName)
            throws UuDBException {
        return getIndices(conn, catalogName, schemaName, null, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<Index> getIndices(final Connection conn, final String schemaName) throws UuDBException {
        return getIndices(conn, getDefaultCatalog(conn), schemaName, null, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<Index> getIndices(final Connection conn) throws UuDBException {
        return getIndices(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), null, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<Index> getIndices(final Connection conn, final Schema schema, final String indexName,
                                        final long retrieveRule) throws UuDBException {
        return getIndices(conn, schema.getCatalogName(), schema.getName(), indexName, retrieveRule);
    }

    @Override
    public Collection<Index> getIndices(final Connection conn, final Schema schema, final String indexName)
            throws UuDBException {
        return getIndices(conn, schema.getCatalogName(), schema.getName(), indexName, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<Index> getIndices(final Connection conn, final Schema schema) throws UuDBException {
        return getIndices(conn, schema.getCatalogName(), schema.getName(), null, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<Procedure> getProcedures(final Connection conn, final String catalogName, final String schemaName,
                                               final String procedurePatternName, final long retrieveRule) throws UuDBException {
        RoutineRetriever routineRetriever = new RoutineRetriever(conn);

        Collection<Procedure> procedures = routineRetriever.retrieveProcedures(catalogName, schemaName,
                procedurePatternName, retrieveRule);

        if (RetrieveRule.COLUMN == (RetrieveRule.COLUMN & retrieveRule)) {
            for (Procedure procedure : procedures) {
                routineRetriever.retrieveProcedureColumns(procedure, retrieveRule);
            }
        }
        return procedures;
    }

    @Override
    public Collection<Procedure> getProcedures(final Connection conn, final String catalogName, final String schemaName,
                                               final long retrieveRule) throws UuDBException {
        return getProcedures(conn, catalogName, schemaName, null, retrieveRule);
    }

    @Override
    public Collection<Procedure> getProcedures(final Connection conn, final String schemaName, final long retrieveRule)
            throws UuDBException {
        return getProcedures(conn, getDefaultCatalog(conn), schemaName, null, retrieveRule);
    }

    @Override
    public Collection<Procedure> getProcedures(final Connection conn, final long retrieveRule) throws UuDBException {
        return getProcedures(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), null, retrieveRule);
    }

    @Override
    public Collection<Procedure> getProcedures(final Connection conn, final String catalogName, final String schemaName)
            throws UuDBException {
        return getProcedures(conn, catalogName, schemaName, null, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<Procedure> getProcedures(final Connection conn, final String schemaName) throws UuDBException {
        return getProcedures(conn, getDefaultCatalog(conn), schemaName, null, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<Procedure> getProcedures(final Connection conn) throws UuDBException {
        return getProcedures(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), null, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<Procedure> getProcedures(final Connection conn, final Schema schema,
                                               final String procedurePatternName, final long retrieveRule) throws UuDBException {
        return getProcedures(conn, schema.getCatalogName(), schema.getName(), procedurePatternName, retrieveRule);
    }

    @Override
    public Collection<Procedure> getProcedures(final Connection conn, final Schema schema, final String procedureName)
            throws UuDBException {
        return getProcedures(conn, schema.getCatalogName(), schema.getName(), procedureName, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<Procedure> getProcedures(final Connection conn, final Schema schema) throws UuDBException {
        return getProcedures(conn, schema.getCatalogName(), schema.getName(), null, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<Function> getFunctions(final Connection conn, final String catalogName, final String schemaName,
                                             final String functionPatternName, final long retrieveRule) throws UuDBException {
        RoutineRetriever routineRetriever = new RoutineRetriever(conn);

        Collection<Function> functions = routineRetriever.retrieveFunctions(catalogName, schemaName,
                functionPatternName, retrieveRule);
        if (RetrieveRule.COLUMN == (RetrieveRule.COLUMN & retrieveRule)) {
            for (Function function : functions) {
                routineRetriever.retrieveFunctionColumns(function, retrieveRule);
            }
        }

        return functions;
    }

    @Override
    public Collection<Function> getFunctions(final Connection conn, final String catalogName, final String schemaName,
                                             final long retrieveRule) throws UuDBException {
        return getFunctions(conn, catalogName, schemaName, null, retrieveRule | RetrieveRule.REGEX);
    }

    @Override
    public Collection<Function> getFunctions(final Connection conn, final String schemaName, final long retrieveRule)
            throws UuDBException {
        return getFunctions(conn, getDefaultCatalog(conn), schemaName, null, retrieveRule | RetrieveRule.REGEX);
    }

    @Override
    public Collection<Function> getFunctions(final Connection conn, final long retrieveRule) throws UuDBException {
        return getFunctions(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), null,
                retrieveRule | RetrieveRule.REGEX);
    }

    @Override
    public Collection<Function> getFunctions(final Connection conn, final String catalogName, final String schemaName)
            throws UuDBException {
        return getFunctions(conn, catalogName, schemaName, null, RetrieveRule.DEFAULT | RetrieveRule.REGEX);
    }

    @Override
    public Collection<Function> getFunctions(final Connection conn, final String schemaName) throws UuDBException {
        return getFunctions(conn, getDefaultCatalog(conn), schemaName, null, RetrieveRule.DEFAULT | RetrieveRule.REGEX);
    }

    @Override
    public Collection<Function> getFunctions(final Connection conn) throws UuDBException {
        return getFunctions(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), null,
                RetrieveRule.DEFAULT | RetrieveRule.REGEX);
    }

    @Override
    public Collection<Function> getFunctions(final Connection conn, final Schema schema,
                                             final String functionPatternName, final long retrieveRule) throws UuDBException {
        return getFunctions(conn, schema.getCatalogName(), schema.getName(), functionPatternName,
                retrieveRule | RetrieveRule.REGEX);
    }

    @Override
    public Collection<Function> getFunctions(final Connection conn, final Schema schema, final String functionName)
            throws UuDBException {
        return getFunctions(conn, schema.getCatalogName(), schema.getName(), functionName, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<Function> getFunctions(final Connection conn, final Schema schema) throws UuDBException {
        return getFunctions(conn, schema.getCatalogName(), schema.getName(), null,
                RetrieveRule.DEFAULT | RetrieveRule.REGEX);
    }

    public Collection<Column> getColumns(final Connection conn, final String catalogName, final String schemaName,
                                         final String tableName, final String columnPatternName, final long retrieveRule) throws UuDBException {
        final Schema schema = new Schema(catalogName, schemaName);
        final Table table = new Table(schema, tableName);
        TableRetriever tableRetriever = new TableRetriever(conn, this);

        tableRetriever.retrieveColumns(table, columnPatternName, retrieveRule);

        if (RetrieveRule.PRIMARY_KEY == (retrieveRule & RetrieveRule.PRIMARY_KEY)) {
            tableRetriever.retrievePrimaryKey(table, retrieveRule);
        }
        return table.getColumns();
    }

    @Override
    public Collection<Column> getColumns(final Connection conn, final String catalogName, final String schemaName,
                                         final String tableName, final long retrieveRule) throws UuDBException {
        return getColumns(conn, catalogName, schemaName, tableName, null, retrieveRule | RetrieveRule.REGEX);
    }

    @Override
    public Collection<Column> getColumns(final Connection conn, final String schemaName, final String tableName,
                                         final long retrieveRule) throws UuDBException {
        return getColumns(conn, getDefaultCatalog(conn), schemaName, tableName, null,
                retrieveRule | RetrieveRule.REGEX);
    }

    @Override
    public Collection<Column> getColumns(final Connection conn, final String tableName, final long retrieveRule)
            throws UuDBException {
        return getColumns(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), tableName, null,
                retrieveRule | RetrieveRule.REGEX);
    }

    @Override
    public Collection<Column> getColumns(final Connection conn, final String catalogName, final String schemaName,
                                         final String tableName) throws UuDBException {
        return getColumns(conn, catalogName, schemaName, tableName, null, RetrieveRule.DEFAULT | RetrieveRule.REGEX);
    }

    @Override
    public Collection<Column> getColumns(final Connection conn, final String schemaName, final String tableName)
            throws UuDBException {
        return getColumns(conn, getDefaultCatalog(conn), schemaName, tableName, null,
                RetrieveRule.DEFAULT | RetrieveRule.REGEX);
    }

    @Override
    public Collection<Column> getColumns(final Connection conn, final String tableName) throws UuDBException {
        return getColumns(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), tableName, null,
                RetrieveRule.DEFAULT | RetrieveRule.REGEX);
    }

    @Override
    public Collection<Column> getColumns(final Connection conn, final Schema schema, final String tableName,
                                         final String columnPatternName, final long retrieveRule) throws UuDBException {
        return getColumns(conn, schema.getCatalogName(), schema.getName(), tableName, columnPatternName,
                retrieveRule | RetrieveRule.REGEX);
    }

    @Override
    public Collection<Column> getColumns(final Connection conn, final Schema schema, final String tableName,
                                         final String columnName) throws UuDBException {
        return getColumns(conn, schema.getCatalogName(), schema.getName(), tableName, columnName, RetrieveRule.DEFAULT);
    }

    public Collection<Column> getColumns(final Connection conn, final Table table, final String columnName,
                                         final long retrieveRule) throws UuDBException {
        Schema schema = table.getSchema();
        String catalogName, schemaName;
        if (schema == null) {
            catalogName = getDefaultCatalog(conn);
            schemaName = getDefaultSchemaName(conn);
        } else {
            catalogName = schema.getCatalogName();
            schemaName = schema.getName();
        }
        return getColumns(conn, catalogName, schemaName, table.getName(), columnName, retrieveRule);
    }

    @Override
    public Collection<Column> getColumns(final Connection conn, final Table table, final String columnName)
            throws UuDBException {
        return getColumns(conn, table, columnName, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<Column> getColumns(final Connection conn, final Table table, final long retrieveRule)
            throws UuDBException {
        return getColumns(conn, table, null, retrieveRule | RetrieveRule.REGEX);
    }

    @Override
    public Collection<Column> getColumns(final Connection conn, final Table table) throws UuDBException {
        return getColumns(conn, table, null, RetrieveRule.DEFAULT | RetrieveRule.REGEX);
    }

    @Override
    public Collection<Sequence> getSequences(final Connection conn, final String catalogName, final String schemaName,
                                             String sequencePatternName, final long retrieveRule) throws UuDBException {
        List<Sequence> sequences = new ArrayList<Sequence>();
        boolean quoted = RetrieveRule.QUOTED == (RetrieveRule.QUOTED & retrieveRule);
        Statement statement = null;
        ResultSet rs = null;
        try {
            StringBuilder sb = new StringBuilder();
            sb.append("SELECT SEQUENCE_NAME, MIN_VALUE, MAX_VALUE, START_VALUE, INCREMENT_BY, LAST_VALUE FROM ");
            if (schemaName != null && !schemaName.isEmpty()) {
                sb.append(schemaName).append(".");
            }
            sb.append("ADQM_SEQUENCE_REGISTER ");
            sequencePatternName = unquote(sequencePatternName);
            boolean regex = RetrieveRule.REGEX == (RetrieveRule.REGEX & retrieveRule);
            Pattern pattern = null;
            if (regex) {
                pattern = Pattern.compile(sequencePatternName);
            }
            Schema schema = new Schema(catalogName, schemaName);
            statement = conn.createStatement();
            rs = statement.executeQuery(sb.toString());

            while (rs.next()) {
                String sn = rs.getString("SEQUENCE_NAME");
                if (regex) {
                    Matcher matcher = pattern.matcher(sn);
                    if (!matcher.matches()) {
                        continue;
                    }
                } else {
                    if (!sequencePatternName.equals(sn)) {
                        continue;
                    }
                }

                Sequence sequence = new Sequence(schema, quote(sn, quoted));
                sequence.setMinValue(rs.getBigDecimal("MIN_VALUE").toBigInteger());
                sequence.setMaxValue(rs.getBigDecimal("MAX_VALUE").toBigInteger());
                sequence.setStartValue(rs.getBigDecimal("START_VALUE").toBigInteger());
                sequence.setIncrementBy(rs.getBigDecimal("INCREMENT_BY").toBigInteger());
                sequence.setLastValue(rs.getBigDecimal("LAST_VALUE").toBigInteger());

                sequences.add(sequence);
            }
        } catch (SQLException ex) {
            throw new UuDBException(ex, "");
        } finally {
            DbUtils.closeQuietly(rs);
            DbUtils.closeQuietly(statement);
        }
        return sequences;
    }

    @Override
    public Collection<Sequence> getSequences(final Connection conn, final String catalogName, final String schemaName,
                                             final long retrieveRule) throws UuDBException {
        return getSequences(conn, catalogName, schemaName, null, retrieveRule | RetrieveRule.REGEX);
    }

    @Override
    public Collection<Sequence> getSequences(final Connection conn, final String schemaName, final long retrieveRule)
            throws UuDBException {
        return getSequences(conn, getDefaultCatalog(conn), schemaName, null, retrieveRule | RetrieveRule.REGEX);
    }

    @Override
    public Collection<Sequence> getSequences(final Connection conn, final long retrieveRule) throws UuDBException {
        return getSequences(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), null,
                retrieveRule | RetrieveRule.REGEX);
    }

    @Override
    public Collection<Sequence> getSequences(final Connection conn, final String catalogName, final String schemaName)
            throws UuDBException {
        return getSequences(conn, catalogName, schemaName, null, RetrieveRule.DEFAULT | RetrieveRule.REGEX);
    }

    @Override
    public Collection<Sequence> getSequences(final Connection conn, final String schemaName) throws UuDBException {
        return getSequences(conn, getDefaultCatalog(conn), schemaName, null, RetrieveRule.DEFAULT | RetrieveRule.REGEX);
    }

    @Override
    public Collection<Sequence> getSequences(final Connection conn) throws UuDBException {
        return getSequences(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), null,
                RetrieveRule.DEFAULT | RetrieveRule.REGEX);
    }

    @Override
    public Collection<Sequence> getSequences(final Connection conn, final Schema schema, final String sequenceName,
                                             final long retrieveRule) throws UuDBException {
        return getSequences(conn, getDefaultCatalog(conn), schema.getName(), sequenceName, retrieveRule);
    }

    @Override
    public Collection<Sequence> getSequences(final Connection conn, final Schema schema, final String sequenceName)
            throws UuDBException {
        return getSequences(conn, getDefaultCatalog(conn), schema.getName(), sequenceName, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<Sequence> getSequences(final Connection conn, final Schema schema) throws UuDBException {
        return getSequences(conn, getDefaultCatalog(conn), schema.getName(), null,
                RetrieveRule.DEFAULT | RetrieveRule.REGEX);
    }

    @Override
    public Schema getSchema(final Connection conn, final String catalogName, final String schemaPatternName,
                            final long retrieveRule) throws UuDBException {
        Collection<Schema> schemas = getSchemas(conn, catalogName, schemaPatternName, retrieveRule);
        if (schemas.isEmpty()) {
            return null;
        }
        return schemas.iterator().next();
    }

    @Override
    public Schema getSchema(final Connection conn, final String catalogName, final String schemaName)
            throws UuDBException {
        return getSchema(conn, catalogName, schemaName, RetrieveRule.DEFAULT);
    }

    @Override
    public Schema getSchema(final Connection conn, final String schemaPatternName, final long retrieveRule)
            throws UuDBException {
        return getSchema(conn, getDefaultCatalog(conn), schemaPatternName, retrieveRule | RetrieveRule.REGEX);
    }

    @Override
    public Schema getSchema(final Connection conn, final String schemaName) throws UuDBException {
        return getSchema(conn, getDefaultCatalog(conn), schemaName, RetrieveRule.DEFAULT);
    }

    @Override
    public Schema getSchema(final Connection conn) throws UuDBException {
        return getSchema(conn, getDefaultCatalog(conn), null, RetrieveRule.DEFAULT | RetrieveRule.REGEX);
    }

    @Override
    public Table getTable(final Connection conn, final String catalogName, final String schemaName,
                          final String tablePatternName, final long retrieveRule) throws UuDBException {
        Collection<Table> tables = getTables(conn, catalogName, schemaName, tablePatternName, retrieveRule);
        if (tables.isEmpty()) {
            return null;
        }
        return tables.iterator().next();
    }

    @Override
    public Table getTable(final Connection conn, final String schemaName, final String tablePatternName,
                          final long retrieveRule) throws UuDBException {
        return getTable(conn, getDefaultCatalog(conn), schemaName, tablePatternName, retrieveRule);
    }

    @Override
    public Table getTable(final Connection conn, final String tablePatternName, final long retrieveRule)
            throws UuDBException {
        return getTable(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), tablePatternName, retrieveRule);
    }

    @Override
    public Table getTable(final Connection conn, final String catalogName, final String schemaName,
                          final String tableName) throws UuDBException {
        return getTable(conn, catalogName, schemaName, tableName, RetrieveRule.DEFAULT);
    }

    @Override
    public Table getTable(final Connection conn, final String schemaName, final String tableName)
            throws UuDBException {
        return getTable(conn, getDefaultCatalog(conn), schemaName, tableName, RetrieveRule.DEFAULT);
    }

    @Override
    public Table getTable(final Connection conn, final String tableName) throws UuDBException {
        return getTable(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), tableName, RetrieveRule.DEFAULT);
    }

    @Override
    public Table getTable(final Connection conn, final Schema schema, final String tablePatternName,
                          final long retrieveRule) throws UuDBException {
        return getTable(conn, schema.getCatalogName(), schema.getName(), tablePatternName, retrieveRule);
    }

    @Override
    public Table getTable(final Connection conn, final Schema schema, final String tableName) throws UuDBException {
        return getTable(conn, schema.getCatalogName(), schema.getName(), tableName, RetrieveRule.DEFAULT);
    }

    @Override
    public View getView(final Connection conn, final String catalogName, final String schemaName,
                        final String viewPatternName, final long retrieveRule) throws UuDBException {
        Collection<View> views = getViews(conn, catalogName, schemaName, viewPatternName, retrieveRule);
        if (views.isEmpty()) {
            return null;
        }
        return views.iterator().next();
    }

    @Override
    public View getView(final Connection conn, final String schemaName, final String viewPatternName,
                        final long retrieveRule) throws UuDBException {
        return getView(conn, getDefaultCatalog(conn), schemaName, viewPatternName, retrieveRule);
    }

    @Override
    public View getView(final Connection conn, final String viewPatternName, final long retrieveRule)
            throws UuDBException {
        return getView(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), viewPatternName, retrieveRule);
    }

    @Override
    public View getView(final Connection conn, final String catalogName, final String schemaName, final String viewName)
            throws UuDBException {
        return getView(conn, catalogName, schemaName, viewName, RetrieveRule.DEFAULT);
    }

    @Override
    public View getView(final Connection conn, final String schemaName, final String viewName) throws UuDBException {
        return getView(conn, getDefaultCatalog(conn), schemaName, viewName, RetrieveRule.DEFAULT);
    }

    @Override
    public View getView(final Connection conn, final String viewName) throws UuDBException {
        return getView(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), viewName, RetrieveRule.DEFAULT);
    }

    @Override
    public View getView(final Connection conn, final Schema schema, final String viewPatternName,
                        final long retrieveRule) throws UuDBException {
        return getView(conn, schema.getCatalogName(), schema.getName(), viewPatternName, retrieveRule);
    }

    @Override
    public View getView(final Connection conn, final Schema schema, final String viewName) throws UuDBException {
        return getView(conn, schema.getCatalogName(), schema.getName(), viewName, RetrieveRule.DEFAULT);
    }

    @Override
    public Index getIndex(final Connection conn, final String catalogName, final String schemaName,
                          final String tableName, final String indexPatternName, final long retrieveRule) throws UuDBException {
        Collection<Index> indices = getTableIndices(conn, catalogName, schemaName, tableName, indexPatternName,
                retrieveRule);
        if (indices.isEmpty()) {
            return null;
        }
        return indices.iterator().next();
    }

    @Override
    public Index getIndex(final Connection conn, final String schemaName, final String tableName,
                          final String indexPatternName, final long retrieveRule) throws UuDBException {
        return getIndex(conn, getDefaultCatalog(conn), schemaName, tableName, indexPatternName, retrieveRule);
    }

    @Override
    public Index getIndex(final Connection conn, final String tableName, final String indexPatternName,
                          final long retrieveRule) throws UuDBException {
        return getIndex(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), tableName, indexPatternName,
                retrieveRule);
    }

    @Override
    public Index getIndex(final Connection conn, final String catalogName, final String schemaName,
                          final String tableName, final String indexName) throws UuDBException {
        return getIndex(conn, catalogName, schemaName, tableName, indexName, RetrieveRule.DEFAULT);
    }

    @Override
    public Index getIndex(final Connection conn, final String schemaName, final String tableName,
                          final String indexName) throws UuDBException {
        return getIndex(conn, getDefaultCatalog(conn), schemaName, tableName, indexName, RetrieveRule.DEFAULT);
    }

    @Override
    public Index getIndex(final Connection conn, final String tableName, final String indexName) throws UuDBException {
        return getIndex(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), tableName, indexName,
                RetrieveRule.DEFAULT);
    }

    @Override
    public Index getIndex(final Connection conn, final Schema schema, final String tableName,
                          final String indexPatternName, final long retrieveRule) throws UuDBException {
        return getIndex(conn, schema.getCatalogName(), schema.getName(), tableName, indexPatternName, retrieveRule);
    }

    @Override
    public Index getIndex(final Connection conn, final Schema schema, final String tableName, final String indexName)
            throws UuDBException {
        return getIndex(conn, schema.getCatalogName(), schema.getName(), tableName, indexName, RetrieveRule.DEFAULT);
    }

    @Override
    public Index getIndex(final Connection conn, final Table table, final String indexPatternName,
                          final long retrieveRule) throws UuDBException {
        Schema schema = table.getSchema();
        String catalogName, schemaName;
        if (schema == null) {
            catalogName = getDefaultCatalog(conn);
            schemaName = getDefaultSchemaName(conn);
        } else {
            catalogName = schema.getCatalogName();
            schemaName = schema.getName();
        }
        return getIndex(conn, catalogName, schemaName, table.getName(), indexPatternName, retrieveRule);
    }

    @Override
    public Index getIndex(final Connection conn, final Table table, final String indexName) throws UuDBException {
        return getIndex(conn, table, indexName, RetrieveRule.DEFAULT);
    }

    @Override
    public Procedure getProcedure(final Connection conn, final String catalogName, final String schemaName,
                                  final String procedurePatternName, final long retrieveRule) throws UuDBException {
        Collection<Procedure> procedures = getProcedures(conn, catalogName, schemaName, procedurePatternName,
                retrieveRule);
        if (procedures.isEmpty()) {
            return null;
        }
        return procedures.iterator().next();
    }

    @Override
    public Procedure getProcedure(final Connection conn, final String schemaName, final String procedurePatternName,
                                  final long retrieveRule) throws UuDBException {
        return getProcedure(conn, getDefaultCatalog(conn), schemaName, procedurePatternName, retrieveRule);
    }

    @Override
    public Procedure getProcedure(final Connection conn, final String procedurePatternName, final long retrieveRule)
            throws UuDBException {
        return getProcedure(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), procedurePatternName,
                retrieveRule);
    }

    @Override
    public Procedure getProcedure(final Connection conn, final String catalogName, final String schemaName,
                                  final String procedureName) throws UuDBException {
        return getProcedure(conn, catalogName, schemaName, procedureName, RetrieveRule.DEFAULT);
    }

    @Override
    public Procedure getProcedure(final Connection conn, final String schemaName, final String procedureName)
            throws UuDBException {
        return getProcedure(conn, getDefaultCatalog(conn), schemaName, procedureName, RetrieveRule.DEFAULT);
    }

    @Override
    public Procedure getProcedure(final Connection conn, final String procedureName) throws UuDBException {
        return getProcedure(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), procedureName,
                RetrieveRule.DEFAULT);
    }

    @Override
    public Procedure getProcedure(final Connection conn, final Schema schema, final String procedurePatternName,
                                  final long retrieveRule) throws UuDBException {
        return getProcedure(conn, schema.getCatalogName(), schema.getName(), procedurePatternName, retrieveRule);
    }

    @Override
    public Collection<ProcedureColumn> getProcedurePatameters(final Connection conn, final String catalogName,
                                                              final String schemaName, final String procedureName, final long retrieveRule) throws UuDBException {
        RoutineRetriever routineRetriever = new RoutineRetriever(conn);
        return routineRetriever.retrieveProcedureColumns(catalogName, schemaName, procedureName, retrieveRule);
    }

    @Override
    public Collection<ProcedureColumn> getProcedurePatameters(final Connection conn, final Schema schema,
                                                              final String procedureName, final long retrieveRule) throws UuDBException {
        String catalogName, schemaName;
        if (schema == null) {
            catalogName = getDefaultCatalog(conn);
            schemaName = getDefaultSchemaName(conn);
        } else {
            catalogName = schema.getCatalogName();
            schemaName = schema.getName();
        }
        return getProcedurePatameters(conn, catalogName, schemaName, procedureName, retrieveRule);
    }

    @Override
    public Collection<ProcedureColumn> getProcedurePatameters(final Connection conn, final Schema schema,
                                                              final String procedureName) throws UuDBException {
        String catalogName, schemaName;
        if (schema == null) {
            catalogName = getDefaultCatalog(conn);
            schemaName = getDefaultSchemaName(conn);
        } else {
            catalogName = schema.getCatalogName();
            schemaName = schema.getName();
        }
        return getProcedurePatameters(conn, catalogName, schemaName, procedureName, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<ProcedureColumn> getProcedurePatameters(final Connection conn, final Procedure procedure)
            throws UuDBException {
        RoutineRetriever routineRetriever = new RoutineRetriever(conn);
        return routineRetriever.retrieveProcedureColumns(procedure, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<ProcedureColumn> getProcedurePatameters(final Connection conn, final Procedure procedure,
                                                              final long retrieveRule) throws UuDBException {
        RoutineRetriever routineRetriever = new RoutineRetriever(conn);
        return routineRetriever.retrieveProcedureColumns(procedure, retrieveRule);
    }

    @Override
    public Collection<ProcedureColumn> getProcedurePatameters(final Connection conn, final String procedureName)
            throws UuDBException {
        return getProcedurePatameters(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), procedureName,
                RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<ProcedureColumn> getProcedurePatameters(final Connection conn, final String procedureName,
                                                              final long retrieveRule) throws UuDBException {
        return getProcedurePatameters(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), procedureName,
                retrieveRule);
    }

    @Override
    public Procedure getProcedure(final Connection conn, final Schema schema, final String procedureName)
            throws UuDBException {
        return getProcedure(conn, schema.getCatalogName(), schema.getName(), procedureName, RetrieveRule.DEFAULT);
    }

    @Override
    public Function getFunction(final Connection conn, final String catalogName, final String schemaName,
                                final String functionPatternName, final long retrieveRule) throws UuDBException {
        Collection<Function> functions = getFunctions(conn, catalogName, schemaName, functionPatternName, retrieveRule);
        if (functions.isEmpty()) {
            return null;
        }
        return functions.iterator().next();
    }

    @Override
    public Function getFunction(final Connection conn, final String schemaName, final String functionPatternName,
                                final long retrieveRule) throws UuDBException {
        return getFunction(conn, getDefaultCatalog(conn), schemaName, functionPatternName, retrieveRule);
    }

    @Override
    public Function getFunction(final Connection conn, final String functionPatternName, final long retrieveRule)
            throws UuDBException {
        return getFunction(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), functionPatternName,
                retrieveRule);
    }

    @Override
    public Function getFunction(final Connection conn, final String catalogName, final String schemaName,
                                final String functionName) throws UuDBException {
        return getFunction(conn, catalogName, schemaName, functionName, RetrieveRule.DEFAULT);
    }

    @Override
    public Function getFunction(final Connection conn, final String schemaName, final String functionName)
            throws UuDBException {
        return getFunction(conn, getDefaultCatalog(conn), schemaName, functionName, RetrieveRule.DEFAULT);
    }

    @Override
    public Function getFunction(final Connection conn, final String functionName) throws UuDBException {
        return getFunction(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), functionName,
                RetrieveRule.DEFAULT);
    }

    @Override
    public Function getFunction(final Connection conn, final Schema schema, final String functionPatternName,
                                final long retrieveRule) throws UuDBException {
        return getFunction(conn, schema.getCatalogName(), schema.getName(), functionPatternName, retrieveRule);
    }

    @Override
    public Function getFunction(final Connection conn, final Schema schema, final String functionName)
            throws UuDBException {
        return getFunction(conn, schema.getCatalogName(), schema.getName(), functionName, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<FunctionColumn> getFunctionPatameters(final Connection conn, final String catalogName,
                                                            final String schemaName, final String functionName, final long retrieveRule) throws UuDBException {
        RoutineRetriever routineRetriever = new RoutineRetriever(conn);
        return routineRetriever.retrieveFunctionColumns(catalogName, schemaName, functionName, retrieveRule);
    }

    @Override
    public Collection<FunctionColumn> getFunctionPatameters(final Connection conn, final Schema schema,
                                                            final String functionName, final long retrieveRule) throws UuDBException {
        String catalogName, schemaName;
        if (schema == null) {
            catalogName = getDefaultCatalog(conn);
            schemaName = getDefaultSchemaName(conn);
        } else {
            catalogName = schema.getCatalogName();
            schemaName = schema.getName();
        }
        return getFunctionPatameters(conn, catalogName, schemaName, functionName, retrieveRule);
    }

    @Override
    public Collection<FunctionColumn> getFunctionPatameters(final Connection conn, final Schema schema,
                                                            final String functionName) throws UuDBException {
        String catalogName, schemaName;
        if (schema == null) {
            catalogName = getDefaultCatalog(conn);
            schemaName = getDefaultSchemaName(conn);
        } else {
            catalogName = schema.getCatalogName();
            schemaName = schema.getName();
        }
        return getFunctionPatameters(conn, catalogName, schemaName, functionName, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<FunctionColumn> getFunctionPatameters(final Connection conn, final Function function)
            throws UuDBException {
        return getFunctionPatameters(conn, function, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<FunctionColumn> getFunctionPatameters(final Connection conn, final Function function,
                                                            final long retrieveRule) throws UuDBException {
        RoutineRetriever routineRetriever = new RoutineRetriever(conn);
        return routineRetriever.retrieveFunctionColumns(function, retrieveRule);
    }

    @Override
    public Collection<FunctionColumn> getFunctionPatameters(final Connection conn, final String functionName)
            throws UuDBException {
        return getFunctionPatameters(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), functionName,
                RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<FunctionColumn> getFunctionPatameters(final Connection conn, final String functionName,
                                                            final long retrieveRule) throws UuDBException {
        return getFunctionPatameters(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), functionName,
                retrieveRule);
    }

    public Column getColumn(final Connection conn, final String catalogName, final String schemaName,
                            final String tableName, final String columnPatternName, final long retrieveRule) throws UuDBException {
        Collection<Column> columns = getColumns(conn, catalogName, schemaName, tableName, columnPatternName,
                retrieveRule);
        if (columns.isEmpty()) {
            return null;
        }
        return columns.iterator().next();
    }

    @Override
    public Column getColumn(final Connection conn, final String schemaName, final String tableName,
                            final String columnPatternName, final long retrieveRule) throws UuDBException {
        return getColumn(conn, getDefaultCatalog(conn), schemaName, tableName, columnPatternName, retrieveRule);
    }

    @Override
    public Column getColumn(final Connection conn, final String tableName, final String columnPatternName,
                            final long retrieveRule) throws UuDBException {
        return getColumn(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), tableName, columnPatternName,
                retrieveRule);
    }

    @Override
    public Column getColumn(final Connection conn, final String catalogName, final String schemaName,
                            final String tableName, final String columnName) throws UuDBException {
        return getColumn(conn, catalogName, schemaName, tableName, columnName, RetrieveRule.DEFAULT);
    }

    @Override
    public Column getColumn(final Connection conn, final String schemaName, final String tableName,
                            final String columnName) throws UuDBException {
        return getColumn(conn, getDefaultCatalog(conn), schemaName, tableName, columnName, RetrieveRule.DEFAULT);
    }

    public Column getColumn(final Connection conn, final Schema schema, final String tableName,
                            final String columnPatternName, final long retrieveRule) throws UuDBException {
        return getColumn(conn, schema.getCatalogName(), schema.getName(), tableName, columnPatternName, retrieveRule);
    }

    @Override
    public Column getColumn(final Connection conn, final Schema schema, final String tableName, final String columnName)
            throws UuDBException {
        return getColumn(conn, schema.getCatalogName(), schema.getName(), tableName, columnName, RetrieveRule.DEFAULT);
    }

    @Override
    public Column getColumn(final Connection conn, final Table table, final String columnPatternName,
                            final long retrieveRule) throws UuDBException {
        Schema schema = table.getSchema();
        String catalogName, schemaName;
        if (schema == null) {
            catalogName = getDefaultCatalog(conn);
            schemaName = getDefaultSchemaName(conn);
        } else {
            catalogName = schema.getCatalogName();
            schemaName = schema.getName();
        }
        return getColumn(conn, catalogName, schemaName, table.getName(), columnPatternName, retrieveRule);
    }

    @Override
    public Column getColumn(Connection conn, Table table, String columnName) throws UuDBException {
        return getColumn(conn, table, columnName, RetrieveRule.DEFAULT);
    }

    @Override
    public Sequence getSequence(final Connection conn, final String catalogName, final String schemaName,
                                String sequenceName, final long retrieveRule) throws UuDBException {
        boolean quoted = RetrieveRule.QUOTED == (RetrieveRule.QUOTED & retrieveRule);
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {

            StringBuilder sb = new StringBuilder();
            sb.append("SELECT SEQUENCE_NAME, MIN_VALUE, MAX_VALUE, START_VALUE, INCREMENT_BY, LAST_VALUE FROM ");
            if (schemaName != null && !schemaName.isEmpty()) {
                sb.append(schemaName).append(".");
            }
            sb.append("ADQM_SEQUENCE_REGISTER WHERE SEQUENCE_NAME = ?");
            sequenceName = unquote(sequenceName);
            Schema schema = new Schema(catalogName, schemaName);

            ps = conn.prepareStatement(sb.toString());
            ps.setString(1, sequenceName);
            rs = ps.executeQuery(sb.toString());

            while (rs.next()) {
                String sn = rs.getString("SEQUENCE_NAME");
                if (!sequenceName.equals(sn)) {
                    continue;
                }

                Sequence sequence = new Sequence(schema, quote(sn, quoted));
                sequence.setMinValue(rs.getBigDecimal("MIN_VALUE").toBigInteger());
                sequence.setMaxValue(rs.getBigDecimal("MAX_VALUE").toBigInteger());
                sequence.setStartValue(rs.getBigDecimal("START_VALUE").toBigInteger());
                sequence.setIncrementBy(rs.getBigDecimal("INCREMENT_BY").toBigInteger());
                sequence.setLastValue(rs.getBigDecimal("LAST_VALUE").toBigInteger());

                return sequence;
            }
        } catch (SQLException ex) {
            throw new UuDBException(ex, "");
        } finally {
            DbUtils.closeQuietly(rs);
            DbUtils.closeQuietly(ps);
        }
        return null;
    }

    @Override
    public Sequence getSequence(final Connection conn, final String schemaName, final String sequenceName,
                                final long retrieveRule) throws UuDBException {
        return getSequence(conn, getDefaultCatalog(conn), schemaName, sequenceName, retrieveRule);
    }

    @Override
    public Sequence getSequence(final Connection conn, final String sequenceName, final long retrieveRule)
            throws UuDBException {
        return getSequence(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), sequenceName, retrieveRule);
    }

    @Override
    public Sequence getSequence(final Connection conn, final String catalogName, final String schemaName,
                                final String sequenceName) throws UuDBException {
        return getSequence(conn, catalogName, schemaName, sequenceName, RetrieveRule.DEFAULT);
    }

    @Override
    public Sequence getSequence(final Connection conn, final String schemaName, final String sequenceName)
            throws UuDBException {
        return getSequence(conn, getDefaultCatalog(conn), schemaName, sequenceName, RetrieveRule.DEFAULT);
    }

    @Override
    public Sequence getSequence(final Connection conn, final String sequenceName) throws UuDBException {
        return getSequence(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), sequenceName,
                RetrieveRule.DEFAULT);
    }

    @Override
    public Sequence getSequence(final Connection conn, final Schema schema, final String sequenceName,
                                final long retrieveRule) throws UuDBException {
        return getSequence(conn, schema.getCatalogName(), schema.getName(), sequenceName, retrieveRule);
    }

    @Override
    public Sequence getSequence(final Connection conn, final Schema schema, final String sequenceName)
            throws UuDBException {
        return getSequence(conn, schema.getCatalogName(), schema.getName(), sequenceName, RetrieveRule.DEFAULT);
    }

    @Override
    public BigInteger nextValue(final Connection conn, final String catalogName, final String schemaName,
                                String sequenceName) throws UuDBException {
        Boolean autoCommit = null;
        BigInteger nextValue = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            autoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            StringBuilder sb = new StringBuilder();
            sb.append("SELECT LAST_VALUE + 1 FROM ");
            if (schemaName != null && !schemaName.isEmpty()) {
                sb.append(schemaName).append(".");
            }
            sb.append("ADQM_SEQUENCE_REGISTER WHERE SEQUENCE_NAME = ?");
            sequenceName = unquote(sequenceName);

            ps = conn.prepareStatement(sb.toString());
            ps.setString(1, sequenceName);
            rs = ps.executeQuery(sb.toString());

            if (rs.next()) {
                nextValue = rs.getBigDecimal(1).toBigInteger();
            }
            conn.commit();
        } catch (SQLException ex) {
            try {
                conn.rollback();
            } catch (SQLException e) {
            }
            throw new UuDBException(ex, "");
        } finally {
            DbUtils.closeQuietly(rs);
            DbUtils.closeQuietly(ps);
            if (autoCommit != null) {
                try {
                    conn.setAutoCommit(autoCommit);
                } catch (SQLException ex) {
                }
            }
        }
        return nextValue;
    }

    @Override
    public BigInteger nextValue(final Connection conn, final String schemaName, final String sequenceName)
            throws UuDBException {
        return nextValue(conn, getDefaultCatalog(conn), schemaName, sequenceName);
    }

    @Override
    public BigInteger nextValue(final Connection conn, final String sequenceName) throws UuDBException {
        return nextValue(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), sequenceName);
    }

    @Override
    public BigInteger nextValue(final Connection conn, final Sequence sequence) throws UuDBException {
        Schema schema = sequence.getSchema();
        String catalogName, schemaName;
        if (schema == null) {
            catalogName = getDefaultCatalog(conn);
            schemaName = getDefaultSchemaName(conn);
        } else {
            catalogName = schema.getCatalogName();
            schemaName = schema.getName();
        }
        return nextValue(conn, catalogName, schemaName, sequence.getName());
    }

    @Override
    public BigInteger currValue(final Connection conn, final String catalogName, final String schemaName,
                                String sequenceName) throws UuDBException {
        BigInteger currValue = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {

            StringBuilder sb = new StringBuilder();
            sb.append("SELECT LAST_VALUE FROM ");
            if (schemaName != null && !schemaName.isEmpty()) {
                sb.append(schemaName).append(".");
            }
            sb.append("ADQM_SEQUENCE_REGISTER WHERE SEQUENCE_NAME = ?");
            sequenceName = unquote(sequenceName);

            ps = conn.prepareStatement(sb.toString());
            ps.setString(1, sequenceName);
            rs = ps.executeQuery(sb.toString());

            if (rs.next()) {
                currValue = rs.getBigDecimal(1).toBigInteger();
            }
        } catch (SQLException ex) {
            throw new UuDBException(ex, "");
        } finally {
            DbUtils.closeQuietly(rs);
            DbUtils.closeQuietly(ps);
        }
        return currValue;
    }

    @Override
    public BigInteger currValue(final Connection conn, final String schemaName, final String sequenceName)
            throws UuDBException {
        return currValue(conn, getDefaultCatalog(conn), schemaName, sequenceName);
    }

    @Override
    public BigInteger currValue(final Connection conn, final String sequenceName) throws UuDBException {
        return currValue(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), sequenceName);
    }

    @Override
    public BigInteger currValue(final Connection conn, final Sequence sequence) throws UuDBException {
        Schema schema = sequence.getSchema();
        String catalogName, schemaName;
        if (schema == null) {
            catalogName = getDefaultCatalog(conn);
            schemaName = getDefaultSchemaName(conn);
        } else {
            catalogName = schema.getCatalogName();
            schemaName = schema.getName();
        }
        return currValue(conn, catalogName, schemaName, sequence.getName());
    }

    @Override
    public void restartValue(final Connection conn, final String catalogName, final String schemaName,
                             String sequenceName, BigInteger restartValue) throws UuDBException {
        if (restartValue == null) {
            restartValue = BigInteger.ZERO;
        }
        sequenceName = unquote(sequenceName);
        PreparedStatement ps = null;
        try {
            StringBuilder sb = new StringBuilder();
            sb.append("UPDATE ");
            if (schemaName != null && !schemaName.isEmpty()) {
                sb.append(schemaName).append(".");
            }
            sb.append("ADQM_SEQUENCE_REGISTER WHERE SEQUENCE_NAME = ? ");
            sb.append("SET LAST_VALUE = ?, START_VALUE = ? ");
            sb.append("WHERE SEQUENCE_NAME = ?");

            ps = conn.prepareStatement(sb.toString());
            ps.setBigDecimal(1, new BigDecimal(restartValue));
            ps.setBigDecimal(2, new BigDecimal(restartValue));
            ps.setString(3, sequenceName);

            ps.execute();
        } catch (SQLException ex) {
            throw new UuDBException(ex, "");
        } finally {
            DbUtils.closeQuietly(ps);
        }
    }

    @Override
    public void restartValue(final Connection conn, final String schemaName, final String sequenceName,
                             BigInteger restartValue) throws UuDBException {
        restartValue(conn, getDefaultCatalog(conn), schemaName, sequenceName, restartValue);
    }

    @Override
    public void restartValue(final Connection conn, final String sequenceName, BigInteger restartValue)
            throws UuDBException {
        restartValue(conn, getDefaultCatalog(conn), getDefaultSchemaName(conn), sequenceName, restartValue);
    }

    @Override
    public void restartValue(final Connection conn, final Sequence sequence, BigInteger restartValue)
            throws UuDBException {
        Schema schema = sequence.getSchema();
        String catalogName, schemaName;
        if (schema == null) {
            catalogName = getDefaultCatalog(conn);
            schemaName = getDefaultSchemaName(conn);
        } else {
            catalogName = schema.getCatalogName();
            schemaName = schema.getName();
        }
        restartValue(conn, catalogName, schemaName, sequence.getName(), restartValue);
    }

    @Override
    public PrimaryKey getPrimaryKey(final Connection conn, final Table table, final long retrieveRule)
            throws UuDBException {
        TableRetriever tableRetriever = new TableRetriever(conn);
        return tableRetriever.retrievePrimaryKey(table, retrieveRule);
    }

    @Override
    public PrimaryKey getPrimaryKey(final Connection conn, final Table table) throws UuDBException {
        return getPrimaryKey(conn, table, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<ForeignKey> getForeignKeys(final Connection conn, final Table table, final long retrieveRule)
            throws UuDBException {
        TableRetriever tableRetriever = new TableRetriever(conn, this);
        return tableRetriever.retrieveForeignKeys(table, retrieveRule).values();
    }

    @Override
    public Collection<ForeignKey> getForeignKeys(final Connection conn, final Table table) throws UuDBException {
        return getForeignKeys(conn, table, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<ForeignKey> getImportedKeys(final Connection conn, final Table table, final long retrieveRule)
            throws UuDBException {
        TableRetriever tableRetriever = new TableRetriever(conn);
        return tableRetriever.retrieveImportedKeys(table, retrieveRule).values();
    }

    @Override
    public Collection<ForeignKey> getImportedKeys(final Connection conn, final Table table) throws UuDBException {
        return getImportedKeys(conn, table, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<ForeignKey> getExportedKeys(final Connection conn, final Table table, final long retrieveRule)
            throws UuDBException {
        TableRetriever tableRetriever = new TableRetriever(conn);
        return tableRetriever.retrieveExportedKeys(table, retrieveRule).values();
    }

    @Override
    public Collection<ForeignKey> getExportedKeys(final Connection conn, final Table table) throws UuDBException {
        return getExportedKeys(conn, table, RetrieveRule.DEFAULT);
    }

    @Override
    public Collection<ColumnDataType> getUserDataTypes(Connection conn, Schema schema) throws UuDBException {
        DatabaseInfoRetriever retriever = new DatabaseInfoRetriever(conn);
        return retriever.retrieveUserDefinedColumnDataTypes(schema.getCatalogName(), schema.getName());
    }

    @Override
    public Collection<ResultsColumn> getColumnsByQuery(final Connection conn, final String vSQL) throws UuDBException {
        String viewSQL = "select * from (" + vSQL + ") tab where 1=0";
        ResultSet rs = null;
        ResultsColumns resultColumns = null;
        Statement statement = null;
        try {
            statement = conn.createStatement();
            rs = statement.executeQuery(viewSQL);
            final ResultsRetriever resultsRetriever = new ResultsRetriever(rs);
            resultColumns = resultsRetriever.retrieveResults();
            return resultColumns.getColumns();
        } catch (SQLException ex) {
            throw new UuDBException(ex, "");
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                }
            }
            if (statement != null) {
                try {
                    statement.close();
                } catch (SQLException e) {
                }
            }
        }
    }

    @Override
    public Collection<Column> getColumnsByView(final Connection conn, final String vSQL) throws UuDBException {
        // postgresql 使用到
        String sql = vSQL;
        String schemaName = null;
        String newViewName = null;
        if (sql.indexOf("&") > 0) {
            sql = sql.substring(0, sql.indexOf("&"));
            schemaName = vSQL.substring((vSQL.indexOf("&") + 1), vSQL.length()).trim();
        }

        String sqlStr1 = "SELECT * FROM (" + sql + ") t_temp_view WHERE 1=0";
        /*
         * 名字是不会重复的
         */
        String viewName = "V" + UUID.randomUUID().toString().toUpperCase().replaceAll("-", "").substring(1, 30);
        newViewName = viewName;
        if (null != schemaName && !schemaName.equals("") && schemaName.length() > 0) {
            newViewName = schemaName + "." + "\"" + viewName + "\"";// postgresql
            // 视图需要加上模式名称
        }
        sqlStr1 = "CREATE VIEW " + newViewName + " AS " + sqlStr1;
        try {
            executeDDL(conn, sqlStr1);
            View view = getView(conn, viewName);
            return getColumns(conn, view);
        } finally {
            executeDDL(conn, "DROP VIEW " + newViewName);
        }
    }

    @Override
    public boolean validateSQL(final Connection conn, final String sqlString) throws UuDBException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean validateDDL(final Connection conn, final String sqlString) throws UuDBException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean validateDQL(final Connection conn, final String sqlString) throws UuDBException {
        boolean flag = true;
        Statement statement = null;
        ResultSet s = null;
        try {
            statement = conn.createStatement();
            s = statement.executeQuery("select 1 from (" + sqlString + ") tab where 1=2");
        } catch (SQLException ex) {
            flag = false;
        } finally {
            if (statement != null) {
                try {
                    statement.close();
                } catch (SQLException e) {
                }
            }
            if (s != null) {
                try {
                    s.close();
                } catch (SQLException e) {
                }
            }
        }
        return flag;
    }

    @Override
    public boolean validateDML(final Connection conn, final String sqlString) throws UuDBException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Map<ProcedureColumn, Object> callPorcedure(final Connection conn, final Procedure procedure,
                                                      final Object[] parameters) throws UuDBException {
        CallableStatement callStmt = null;
        try {
            /*
             * 获取存储过程调用的SQL
             */
            StringBuilder paramSqlSb = new StringBuilder("");
            boolean hasReturnParam = false;
            List<ProcedureColumn> params = procedure.getColumns();
            int inParamConut = 0;
            if (params != null && !params.isEmpty()) {
                int i = 0;
                for (ProcedureColumn param : params) {
                    switch (param.getColumnType()) {
                        case in:
                        case inOut:
                            if (i++ > 0) {
                                paramSqlSb.append(", ");
                            }
                            paramSqlSb.append("?");
                            inParamConut++;
                            break;
                        case out:
                            if (i++ > 0) {
                                paramSqlSb.append(", ");
                            }
                            paramSqlSb.append("?");
                            break;
                        case result:
                        case returnValue:
                            hasReturnParam = true;
                            break;
                        default:
                            throw new SQLException("Unknown procedure(" + procedure.getFullName() + ") parameter.");
                    }
                }
            }

            if (inParamConut > parameters.length) {
                throw new UuDBException("MetaDialect.callPorcedure Failed : lack of parameters");
            }
            String procedureFullName = procedure.getFullName();
            StringBuilder callSqlSb = new StringBuilder("{");
            if (hasReturnParam) {
                callSqlSb.append("? = ");
            }
            callSqlSb.append("call ").append(procedureFullName);
            callSqlSb.append("(").append(paramSqlSb).append(")}");
            /*
             * 配置存储过程
             */

            callStmt = conn.prepareCall(callSqlSb.toString());
            int i = 0;
            for (ProcedureColumn param : params) {
                int jdbcType = param.getType().getJdbcType();
                switch (param.getColumnType()) {
                    case in:
                        callStmt.setObject(i + 1, parameters[i]);
                        break;
                    case inOut:
                        callStmt.setObject(i + 1, parameters[i]);
                        callStmt.registerOutParameter(i + 1, jdbcType);
                        break;
                    case out:
                    case result:
                    case returnValue:
                        callStmt.registerOutParameter(i + 1, jdbcType);
                        break;
                    default:
                        throw new SQLException("Unknown procedure(" + procedure.getFullName() + ") parameter.");
                }
                ++i;
            }

            callStmt.execute();

            Map<ProcedureColumn, Object> returnVal = new HashMap<ProcedureColumn, Object>();
            i = 0;
            for (ProcedureColumn param : params) {
                ++i;
                switch (param.getColumnType()) {
                    case out:
                    case result:
                    case returnValue:
                        returnVal.put(param, callStmt.getObject(i + 1));
                        break;
                }
            }
            return returnVal;
        } catch (SQLException ex) {
            throw new UuDBException(ex, "MetaDialect.callPorcedure Failed : " + ex.getMessage());
        } finally {
            if (callStmt != null) {
                try {
                    callStmt.close();
                } catch (SQLException e) {
                }
            }
        }
    }

    @Override
    public int getJdbcType(final int javaType) {
        return typeResolver.getJdbcType(javaType);
    }

    @Override
    public int[] getCandidateJdbcTypes(final int javaType) {
        return typeResolver.getCandidateJdbcTypes(javaType);
    }

    @Override
    public int getJavaType(final int jdbcType) {
        return typeResolver.getJavaType(jdbcType);
    }

    @Override
    public int[] getCandidateJavaTypes(final int jdbcType) {
        return typeResolver.getCandidateJavaTypes(jdbcType);
    }

    @Override
    public String getJdbcTypeName(final int jdbcType) {
        return typeResolver.getJdbcTypeName(jdbcType);
    }

    @Override
    public String getJavaTypeName(final int javaType) {
        return typeResolver.getJavaTypeName(javaType);
    }

    @Override
    public int getJdbcType(final String jdbcTypeName) {
        return typeResolver.getJdbcType(jdbcTypeName);
    }

    @Override
    public int getJavaType(final String javaTypeName) {
        return typeResolver.getJavaType(javaTypeName);
    }

    @Override
    public Collection<ColumnDataType> getColumnDataTypes() {
        return jdbcTypes;
    }

    @Override
    public Collection<ColumnDataType> getColumnDataTypes(int jdbcType) {
        Collection<ColumnDataType> columnDataTypes = new ArrayList<ColumnDataType>();

        for (ColumnDataType columnDataType : jdbcTypes) {
            if (columnDataType.getJdbcType() == jdbcType) {
                columnDataTypes.add(columnDataType);
            }
        }
        return columnDataTypes;
    }

    @Override
    public Collection<ColumnDataType> getColumnDataTypes(int jdbcType, int precision) {
        Collection<ColumnDataType> columnDataTypes = new ArrayList<ColumnDataType>();

        for (ColumnDataType columnDataType : jdbcTypeMap.get(jdbcType)) {
            if (columnDataType.getJdbcType() == jdbcType) {
                if (columnDataType.getPrecision() >= precision) {
                    columnDataTypes.add(columnDataType);
                }
            }
        }
        return columnDataTypes;
    }

    @Override
    public Collection<ColumnDataType> getColumnDataTypes(String jdbcTypeName) {
        return columnDataTypeMap.get(jdbcTypeName);
    }

    @Override
    public Collection<ColumnDataType> getColumnDataTypes(final String jdbcTypeName, final int precision) {
        Collection<ColumnDataType> columnDataTypes = new ArrayList<ColumnDataType>();

        for (ColumnDataType columnDataType : columnDataTypeMap.get(jdbcTypeName)) {
            if (columnDataType.getName().equalsIgnoreCase(jdbcTypeName)) {
                if (columnDataType.getPrecision() >= precision) {
                    columnDataTypes.add(columnDataType);
                }
            }
        }
        return columnDataTypes;
    }

    @Override
    public Collection<String> getKeyWords() {
        return keywords;
    }

    @Override
    public boolean isKeyWord(String identifier) {
        return keywords.contains(identifier);
    }

    @Override
    public SystemFunction getSystemFunction(final String systemFunctionName) throws UuDBException {
        return systemFunctions.get(systemFunctionName);
    }

    @Override
    public Collection<SystemFunction> getSystemFunctions() throws UuDBException {
        return systemFunctions.values();
    }

    @Override
    public String urlWithCharset(String url, String charSet) throws UuDBException {
        return url;
    }

    @Override
    public String getUserName(final Connection connection) throws UuDBException {
        String user = "";
        try {
            DatabaseMetaData meta = connection.getMetaData();
            user = meta.getUserName();
        } catch (SQLException ex) {
            throw new UuDBException(ex, "MetaDialect.getUserName Failed.");
        }

        return user;
    }

    @Override
    public Boolean executeDDL(final Connection conn, final String sql) throws UuDBException {
        return executeDDL(conn, sql, null);
    }

    @Override
    public Boolean executeDDL(final Connection conn, final String sql, final Object[] args) throws UuDBException {
        try {
            return ExecuteRunner.executeDDL(conn, sql, args);
        } catch (SQLException ex) {
            throw new UuDBException(ex, "MetaDialect.executeDDL Failed." + ex.getMessage());
        }
    }

    @Override
    public <T> T executeDQL(final Connection conn, final String sql, final Object[] args, ResultSetHandler<T> handler)
            throws UuDBException {
        try {
            return new QueryRunner().query(conn, sql, handler, args);
        } catch (SQLException ex) {
            throw new UuDBException(ex, "MetaDialect.executeDQL Failed.");
        }
    }

    @Override
    public <T> T executeDQL(final Connection conn, final String sql, ResultSetHandler<T> handler)
            throws UuDBException {
        // return executeDQL(conn, sql, null, handler);
        try {
            return new QueryRunner().query(conn, sql, handler);
        } catch (SQLException ex) {
            throw new UuDBException(ex, "MetaDialect.executeDQL Failed.");
        }
    }

    /**
     * 执行DDL SQL语句 包括创建表、索引、视图，删除表、索引、视图
     *
     * @param conn
     * @param sql
     * @param args
     * @return
     * @throws UuDBException
     */
    @Override
    public Integer executeDML(final Connection conn, final String sql, final Object[] args) throws UuDBException {
        try {
            return ExecuteRunner.executeDML(conn, sql, args);
        } catch (SQLException ex) {
            throw new UuDBException(ex, "MetaDialect.executeDML Failed.");
        }
    }

    @Override
    public Integer executeDML(final Connection conn, final String sql) throws UuDBException {
        return executeDML(conn, sql, null);
    }

    /*
     * 针对只执行，且不知道执行的是什么类型的语句，且不需要结果返回的
     */
    @Override
    public void execute(final Connection conn, final String sql) throws UuDBException {
        execute(conn, sql, null);
    }

    @Override
    public void execute(final Connection conn, final String sql, final Object[] args) throws UuDBException {
        try {
            ExecuteRunner.execute(conn, sql, args);
        } catch (SQLException ex) {
            throw new UuDBException(ex, "MetaDialect.execute Failed.");
        }
    }

    @Override
    public synchronized void initialize(Connection connection) throws UuDBException {
        if (!columnDataTypeMap.isEmpty()) {
            return;
        }
        final Schema systemSchema = new Schema();

        MetadataResultSet results = null;
        try {
            DatabaseMetaData metaData = connection.getMetaData();
            results = new MetadataResultSet(metaData.getTypeInfo());
            while (results.next()) {
                final String typeName = results.getString("TYPE_NAME");
                final int jdbcType = results.getInt("DATA_TYPE", 0);
                final int precision = results.getInt("PRECISION", 0);
                final String literalPrefix = results.getString("LITERAL_PREFIX");
                final String literalSuffix = results.getString("LITERAL_SUFFIX");
                final String createParameters = results.getString("CREATE_PARAMS");
                final boolean isNullable = results.getInt("NULLABLE",
                        DatabaseMetaData.typeNullableUnknown) == DatabaseMetaData.typeNullable;
                final boolean isCaseSensitive = results.getBoolean("CASE_SENSITIVE");
                final SearchableType searchable = SearchableType
                        .valueOf(results.getInt("SEARCHABLE", SearchableType.unknown.ordinal()));
                final boolean isUnsigned = results.getBoolean("UNSIGNED_ATTRIBUTE");
                final boolean isFixedPrecisionScale = results.getBoolean("FIXED_PREC_SCALE");
                final boolean isAutoIncremented = results.getBoolean("AUTO_INCREMENT");
                final String localTypeName = results.getString("LOCAL_TYPE_NAME");
                final int minimumScale = results.getInt("MINIMUM_SCALE", 0);
                final int maximumScale = results.getInt("MAXIMUM_SCALE", 0);
                final int numPrecisionRadix = results.getInt("NUM_PREC_RADIX", 0);
                final ColumnDataType columnDataType = new ColumnDataType(systemSchema, typeName);
                columnDataType.setJdbcType(jdbcType);
                columnDataType.setPrecision(precision);
                columnDataType.setLiteralPrefix(literalPrefix);
                columnDataType.setLiteralSuffix(literalSuffix);
                columnDataType.setCreateParameters(createParameters);
                columnDataType.setNullable(isNullable);
                columnDataType.setCaseSensitive(isCaseSensitive);
                columnDataType.setSearchable(searchable);
                columnDataType.setUnsigned(isUnsigned);
                columnDataType.setFixedPrecisionScale(isFixedPrecisionScale);
                columnDataType.setAutoIncrementable(isAutoIncremented);
                columnDataType.setLocalTypeName(localTypeName);
                columnDataType.setMinimumScale(minimumScale);
                columnDataType.setMaximumScale(maximumScale);
                columnDataType.setNumPrecisionRadix(numPrecisionRadix);

                columnDataType.addAttributes(results.getAttributes());

                jdbcTypes.add(columnDataType);
                List<ColumnDataType> types = columnDataTypeMap.get(typeName);
                if (types == null) {
                    types = new ArrayList<ColumnDataType>();
                    columnDataTypeMap.put(typeName, types);
                }
                types.add(columnDataType);

                types = jdbcTypeMap.get(jdbcType);
                if (types == null) {
                    types = new ArrayList<ColumnDataType>();
                    jdbcTypeMap.put(jdbcType, types);
                }
                types.add(columnDataType);
            }

            /*
             * 关键字
             */
            final String keyWordFilename = getKeywordsFileName();
            InputStream is = TypeResolver.class.getResourceAsStream(keyWordFilename);
            BufferedReader dr = new BufferedReader(new InputStreamReader(is));
            String line;
            while ((line = dr.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                keywords.add(line);
            }

            /*
             * 系统函数
             */
            final String systemFunctionFilename = getSystemFunctionsFileName();
            InputStream fis = TypeResolver.class.getResourceAsStream(systemFunctionFilename);
            systemFunctions = ParserFunction.parserFunctions(fis);

            /*
             * 取元数据的本地sql
             */
            final String schemaInfomationsFilename = getSchemaInfomationFileName();
            InputStream siis = TypeResolver.class.getResourceAsStream(schemaInfomationsFilename);
            Properties properties = new Properties();
            properties.load(siis);
            for (Map.Entry entry : properties.entrySet()) {
                String key = entry.getKey().toString();
                String value = entry.getValue().toString();
                schemaInfomations.put(key, value);
            }
        } catch (Exception ex) {
            throw new UuDBException(ex, "MetaDialect.initialize Failed : " + ex.getMessage());
        } finally {
            try {
                if (results != null)
                    results.close();
            } catch (SQLException ex) {
            }
        }
    }
}
