package com.hxf.lib.db.dialect.def;

import com.hxf.lib.db.constants.*;
import com.hxf.lib.db.dialect.MetaDialect;
import com.hxf.lib.db.metamodel.*;
import com.hxf.lib.db.util.MetadataResultSet;
import com.hxf.lib.db.util.Utility;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class TableRetriever extends AbstractRetriever {

    private static final Log LOGGER = LogFactory.getLog(TableRetriever.class.getName());

    private static String[] toStrings(final Collection<TableType> tableTypes) {
        if (tableTypes == null || tableTypes.isEmpty()) {
            return new String[0];
        }

        final List<String> tableTypeStrings = new ArrayList<String>(tableTypes.size());
        for (final TableType tableType : tableTypes) {
            if (tableType != null) {
                tableTypeStrings.add(tableType.toString().toUpperCase(Locale.ENGLISH));
            }
        }
        return tableTypeStrings.toArray(new String[tableTypeStrings.size()]);
    }

    public TableRetriever(final Connection connection) throws UuDBException {
        super(connection);
    }

    public TableRetriever(final Connection connection, final MetaDialect metaDialect) {
        super(connection, metaDialect);
    }

    public Collection<Column> retrieveColumns(final Table table, final long retrieveRule) throws UuDBException {
        return retrieveColumns(table, null, retrieveRule);
    }

    public Collection<Column> retrieveColumns(final Table table, final String namePattern, final long retrieveRule) throws UuDBException {
        MetadataResultSet results = null;
        boolean quoted = RetrieveRule.QUOTED == (RetrieveRule.QUOTED & retrieveRule);
        Collection<Column> columns = new ArrayList<Column>();
        try {
            results = new MetadataResultSet(getMetaData().getColumns(
                    unquoted(table.getSchema().getCatalogName()),
                    unquoted(table.getSchema().getName()),
                    unquoted(table.getName()),
                    unquoted(namePattern)));
            while (results.next()) {
                // Get the "COLUMN_DEF" value first as it the Oracle drivers
                // don't handle it properly otherwise.
                // http://issues.apache.org/jira/browse/DDLUTILS-29?page=all
                final String defaultValue = results.getString("COLUMN_DEF");

                final String columnCatalogName = quoted(results.getString("TABLE_CAT"), quoted);
                final String schemaName = quoted(results.getString("TABLE_SCHEM"), quoted);
                final String tableName = quoted(results.getString("TABLE_NAME"), quoted);
                final String columnName = quoted(results.getString("COLUMN_NAME"), quoted);

                if (equal(table.getName(), tableName) && (StringUtils.isBlank(table.getSchema().getName())||belongsToSchema(table, columnCatalogName, schemaName))) {

                    Column column = lookupOrCreateColumn(table, columnName);
                    final int ordinalPosition = results.getInt("ORDINAL_POSITION", 0);
                    final int dataType = results.getInt("DATA_TYPE", 0);
                    final String typeName = results.getString("TYPE_NAME");
                    final int size = results.getInt("COLUMN_SIZE", 0);
                    final int decimalDigits = results.getInt("DECIMAL_DIGITS", 0);
                    final boolean isNullable = results.getInt("NULLABLE", DatabaseMetaData.columnNullableUnknown) == DatabaseMetaData.columnNullable;
                    final String remarks = results.getString("REMARKS");

                    column.setOrdinalPosition(ordinalPosition);
                    column.setType(lookupOrCreateColumnDataType(table.getSchema(), dataType, typeName));
                    column.setPrecision(size);
                    column.setScale(decimalDigits);
                    column.setRemarks(remarks);
                    column.setNullable(isNullable);
                    if (defaultValue != null) {
                        column.setDefaultValue(defaultValue);
                    }

                    column.addAttributes(results.getAttributes());
                    columns.add(column);
                    table.addColumn(column);
                }
            }

        } catch (final SQLException ex) {
            throw new UuDBException(ex, "Could not retrieve columns for table " + table);
        } finally {
            if (results != null) {
                try {
                    results.close();
                } catch (SQLException ex) {
                }
            }
        }
        return columns;
    }
    
    public ColumnDataType lookupOrCreateColumnDataType(Schema schema, int jdbcType, String jdbcTypeNmae) throws UuDBException {
        Collection<ColumnDataType> columnDataTypes = getMetaDialect().getColumnDataTypes(jdbcTypeNmae);
        ColumnDataType columnDataType;
        if (columnDataTypes == null || columnDataTypes.isEmpty()) {
            columnDataType = new ColumnDataType(schema, jdbcTypeNmae);
            columnDataType.setJdbcType(jdbcType);
        } else {
            columnDataType = columnDataTypes.iterator().next();
        }
        return columnDataType;

    }
    /**
     * @Description: 统一查询Schema下所有表的列，调用方法前表必须已经存在      
     * @Title: retrieveColumnsOfAll
     * @param tableMap 以catalogName_tableSchem_tableName为键的表集合
     * @param table 表信息
     * @param retrieveRule
     * @throws UuDBException void  
     * @author: huafu.su 
     * @date: 2020年5月29日 上午10:45:21
     */
    public void retrieveColumnsOfAll(final Map<String, Table> tableMap, final Table table, final long retrieveRule) throws UuDBException {
        MetadataResultSet results = null;
        boolean quoted = RetrieveRule.QUOTED == (RetrieveRule.QUOTED & retrieveRule);
        Collection<Column> columns = new ArrayList<Column>();
        try {
        	if(tableMap == null || tableMap.isEmpty()){
        		return;
        	}
            results = new MetadataResultSet(getMetaData().getColumns(
                    unquoted(table.getSchema().getCatalogName()),
                    unquoted(table.getSchema().getName()), null,  null));
            while (results.next()) {
                // Get the "COLUMN_DEF" value first as it the Oracle drivers
                // don't handle it properly otherwise.
                // http://issues.apache.org/jira/browse/DDLUTILS-29?page=all
                final String defaultValue = results.getString("COLUMN_DEF");

                final String columnCatalogName = quoted(results.getString("TABLE_CAT"), quoted);
                final String schemaName = quoted(results.getString("TABLE_SCHEM"), quoted);
                final String tableName = quoted(results.getString("TABLE_NAME"), quoted);
                final String columnName = quoted(results.getString("COLUMN_NAME"), quoted);
                String key = columnCatalogName + "_" + schemaName + "_"+ tableName;
                Table tableTemp =  tableMap.get(key);
                if(tableTemp == null){
                	continue;
                }
                if (equal(tableTemp.getName(), tableName) 
                		&& (StringUtils.isBlank(tableTemp.getSchema().getName())||belongsToSchema(tableTemp, columnCatalogName, schemaName))) {

                    Column column = lookupOrCreateColumn(tableTemp, columnName);
                    final int ordinalPosition = results.getInt("ORDINAL_POSITION", 0);
                    final int dataType = results.getInt("DATA_TYPE", 0);
                    final String typeName = results.getString("TYPE_NAME");
                    final int size = results.getInt("COLUMN_SIZE", 0);
                    final int decimalDigits = results.getInt("DECIMAL_DIGITS", 0);
                    final boolean isNullable = results.getInt("NULLABLE", DatabaseMetaData.columnNullableUnknown) == DatabaseMetaData.columnNullable;
                    final String remarks = results.getString("REMARKS");

                    column.setOrdinalPosition(ordinalPosition);
                    column.setType(lookupOrCreateColumnDataType(tableTemp.getSchema(), dataType, typeName));
                    column.setPrecision(size);
                    column.setScale(decimalDigits);
                    column.setRemarks(remarks);
                    column.setNullable(isNullable);
                    if (defaultValue != null) {
                        column.setDefaultValue(defaultValue);
                    }

                    column.addAttributes(results.getAttributes());
                    columns.add(column);
                    tableTemp.addColumn(column);
                }
            }

        } catch (final SQLException ex) {
            throw new UuDBException(ex, "Could not retrieve columns for Schema " + table.getSchema().getName());
        } finally {
            if (results != null) {
                try {
                    results.close();
                } catch (SQLException ex) {
                }
            }
        } 
    }

    public NamedObjectList<ForeignKey> retrieveImportedKeys(final Table table, final long retrieveRule) throws UuDBException {
        final NamedObjectList<ForeignKey> foreignKeys = new NamedObjectList<ForeignKey>();
        MetadataResultSet results;

        try {
            final DatabaseMetaData metaData = getMetaData();
            results = new MetadataResultSet(metaData.getImportedKeys(unquoted(table.getSchema().getCatalogName()),
                    unquoted(table.getSchema().getName()),
                    unquoted(table.getName())));
            createForeignKeys(table,results, foreignKeys, retrieveRule);
        } catch (final SQLException ex) {
            throw new UuDBException(ex, "Could not retrieve forign keys for table " + table);
        }
        return foreignKeys;
    }

    public NamedObjectList<ForeignKey> retrieveExportedKeys(final Table table, final long retrieveRule) throws UuDBException {
        final NamedObjectList<ForeignKey> foreignKeys = new NamedObjectList<ForeignKey>();
        MetadataResultSet results;

        try {
            final DatabaseMetaData metaData = getMetaData();

            results = new MetadataResultSet(metaData.getExportedKeys(unquoted(table.getSchema().getCatalogName()),
                    unquoted(table.getSchema().getName()),
                    unquoted(table.getName())));
            createForeignKeys(table,results, foreignKeys, retrieveRule);
        } catch (final SQLException ex) {
            throw new UuDBException(ex, "Could not retrieve forign keys for table " + table);
        }
        return foreignKeys;
    }

    public NamedObjectList<ForeignKey> retrieveForeignKeys(final Table table, final long retrieveRule) throws UuDBException {
        final NamedObjectList<ForeignKey> foreignKeys = new NamedObjectList<ForeignKey>();
        MetadataResultSet results;

        try {
            final DatabaseMetaData metaData = getMetaData();
            results = new MetadataResultSet(metaData.getImportedKeys(unquoted(table.getSchema().getCatalogName()),
                    unquoted(table.getSchema().getName()),
                    unquoted(table.getName())));
            createForeignKeys(table,results, foreignKeys, retrieveRule);
            
            ////注释下面代码：外键不属于被引用的表 修复某个表的外键对应的引用表（参考表）也被强行加了这个外键记录 hxf 20180629
            /*results = new MetadataResultSet(metaData.getExportedKeys(unquoted(table.getSchema().getCatalogName()),
                    unquoted(table.getSchema().getName()),
                    unquoted(table.getName())));
            createForeignKeys(results, foreignKeys, retrieveRule);*/
            if(foreignKeys.size()>0){
                for(ForeignKey fk:foreignKeys){
                    table.addForeignKey(fk);
                }
            }

        } catch (final SQLException ex) {
            throw new UuDBException(ex, "Could not retrieve forign keys for table " + table);
        }
        return foreignKeys;
    }

    public void retrieveForeignKeyOfAll(final Map<String, Table> tableMap, final Table table, final long retrieveRule) throws UuDBException {
//        final NamedObjectList<ForeignKey> foreignKeys = new NamedObjectList<ForeignKey>();
        MetadataResultSet results;
        try {
        	if(tableMap == null || tableMap.isEmpty()){
        		return;
        	}
            final DatabaseMetaData metaData = getMetaData();
            results = new MetadataResultSet(metaData.getImportedKeys(unquoted(table.getSchema().getCatalogName()),
                    unquoted(table.getSchema().getName()),
                    unquoted(table.getName())));
//            createForeignKeys(table,results, foreignKeys, retrieveRule);
            boolean quoted = RetrieveRule.QUOTED == (RetrieveRule.QUOTED & retrieveRule);
            try {
                while (results.next()) {
                    String foreignKeyName = quoted(results.getString("FK_NAME"), quoted);
                    if (Utility.isBlank(foreignKeyName)) {
                        foreignKeyName = UNKNOWN;
                    }

                    final String pkTableCatalogName = quoted(results.getString("PKTABLE_CAT"), quoted);
                    final String pkTableSchemaName = quoted(results.getString("PKTABLE_SCHEM"), quoted);
                    final String pkTableName = quoted(results.getString("PKTABLE_NAME"), quoted);
                    final String pkColumnName = quoted(results.getString("PKCOLUMN_NAME"), quoted);

                    final String fkTableCatalogName = quoted(results.getString("FKTABLE_CAT"), quoted);
                    final String fkTableSchemaName = quoted(results.getString("FKTABLE_SCHEM"), quoted);
                    final String fkTableName = quoted(results.getString("FKTABLE_NAME"), quoted);
                    final String fkColumnName = quoted(results.getString("FKCOLUMN_NAME"), quoted);
                    String key = pkTableCatalogName + "_" + pkTableSchemaName + "_"+ pkTableName;
                    Table tableTemp =  tableMap.get(key);
                    if(tableTemp == null){
                    	continue;
                    }
                    ForeignKey foreignKey = new ForeignKey(tableTemp,foreignKeyName);
                    final int keySequence = results.getInt("KEY_SEQ", 0);
                    final int updateRule = results.getInt("UPDATE_RULE", ForeignKeyUpdateRule.unknown.getId());
                    final int deleteRule = results.getInt("DELETE_RULE", ForeignKeyUpdateRule.unknown.getId());
                    final int deferrability = results.getInt("DEFERRABILITY", ForeignKeyDeferrability.unknown.getId());

                    final Column pkColumn = lookupOrCreateColumn(pkTableCatalogName,
                            pkTableSchemaName,
                            pkTableName,
                            pkColumnName);
                    final Column fkColumn = lookupOrCreateColumn(fkTableCatalogName,
                            fkTableSchemaName,
                            fkTableName,
                            fkColumnName);
                    // Make a direct connection between the two columns
                    if (pkColumn != null && fkColumn != null) {
                        foreignKey.addColumnReference(keySequence, pkColumn, fkColumn);
                        foreignKey.setUpdateRule(ForeignKeyUpdateRule.valueOf(updateRule));
                        foreignKey.setDeleteRule(ForeignKeyUpdateRule.valueOf(deleteRule));
                        foreignKey.setDeferrability(ForeignKeyDeferrability.valueOf(deferrability));
                        foreignKey.addAttributes(results.getAttributes());
                        foreignKey.setReferenceSchema(pkColumn.getSchema().getFullName());
                        foreignKey.setReferenceTable(fkColumn.getSchema().getFullName());
                        fkColumn.setReferencedColumn(pkColumn);
                        pkColumn.getParent().addForeignKey(foreignKey);
                        fkColumn.getParent().addForeignKey(foreignKey);
                    }
                    tableTemp.addForeignKey(foreignKey);
                }
            } catch (SQLException ex) {
                throw new UuDBException(ex, "");
            } finally {
                if (results != null) {
                    try {
                        results.close();
                    } catch (SQLException ex) {
                    }
                }
            }
        } catch (final SQLException ex) {
            throw new UuDBException(ex, "Could not retrieve forign keys for Schema " + table.getSchema().getName());
        }
    }




    public Collection<Index> retrieveIndices(final Table table, final String indexPatternName, final boolean unique, final long retrieveRule) throws UuDBException {
        try {
            retrieveIndices1(table, indexPatternName, unique, retrieveRule);
        } catch (final UuDBException e) {
            retrieveIndices2(table, indexPatternName, unique, retrieveRule);
        }

        return table.getIndices();
    }

    /**
     * @Description: 统一查询Schema下所有表的主键，调用方法前表的列必须已经存在      
     * @Title: retrievePrimaryKeyOfAll
     * @param tableMap 以catalogName_tableSchem_tableName为键的表集合
     * @param table 表信息
     * @param retrieveRule
     * @throws UuDBException void  
     * @author: huafu.su 
     * @date: 2020年5月29日 上午10:26:33
     */
    public void retrievePrimaryKeyOfAll(final Map<String, Table> tableMap, final Table table, final long retrieveRule) throws UuDBException {
        MetadataResultSet results = null;
        try {
        	if(tableMap == null || tableMap.isEmpty()){
        		return;
        	}
            results = new MetadataResultSet(getMetaData().getPrimaryKeys(unquoted(table.getSchema().getCatalogName()),
                    unquoted(table.getSchema().getName()), null));
            boolean quoted = RetrieveRule.QUOTED == (RetrieveRule.QUOTED & retrieveRule);
            PrimaryKey primaryKey = null;
            while (results.next()) {
                // "TABLE_CAT", "TABLE_SCHEM", "TABLE_NAME"
            	final String catalogName = quoted(results.getString("TABLE_CAT"), quoted);
            	final String tableSchem = quoted(results.getString("TABLE_SCHEM"), quoted);
            	final String tableName = quoted(results.getString("TABLE_NAME"), quoted);
                final String columnName = quoted(results.getString("COLUMN_NAME"), quoted);
                final String primaryKeyName = quoted(results.getString("PK_NAME"), quoted);
                final int keySequence = Integer.parseInt(results.getString("KEY_SEQ"));
                String key = catalogName + "_" + tableSchem + "_"+ tableName;
                Table tableTemp =  tableMap.get(key);
                if(tableTemp == null){
                	continue;
                }
                primaryKey = tableTemp.getPrimaryKey();
                if (primaryKey == null) {
                    primaryKey = new PrimaryKey(tableTemp, primaryKeyName);
                }

                Column column = tableTemp.getColumn(columnName);
                //retrieve column
                if (column == null) {
                    retrieveColumns(tableTemp, columnName, retrieveRule);
                    column = tableTemp.getColumn(columnName);
                }
                // Register primary key information
                if (column != null) {
                    column.setPartOfPrimaryKey(true);
                    final IndexColumn indexColumn = new IndexColumn(primaryKey, column);
                    indexColumn.setSortSequence(IndexColumnSortSequence.ascending);
                    indexColumn.setIndexOrdinalPosition(keySequence);
                    primaryKey.addColumn(indexColumn);
                }

                tableTemp.setPrimaryKey(primaryKey);
            }
        } catch (final SQLException ex) {
            throw new UuDBException(ex, "Could not retrieve primary keys for Schema " + table.getSchema().getName());
        } finally {
            if (results != null) {
                try {
                    results.close();
                } catch (SQLException ex) {
                }
            }
        }
    }
    
    public PrimaryKey retrievePrimaryKey(final Table table, final long retrieveRule) throws UuDBException {
        MetadataResultSet results = null;
        try {
            results = new MetadataResultSet(getMetaData().getPrimaryKeys(unquoted(table.getSchema().getCatalogName()),
                    unquoted(table.getSchema().getName()),
                    unquoted(table.getName())));

            boolean quoted = RetrieveRule.QUOTED == (RetrieveRule.QUOTED & retrieveRule);
            PrimaryKey primaryKey = null;
            while (results.next()) {
                // "TABLE_CAT", "TABLE_SCHEM", "TABLE_NAME"
                final String columnName = quoted(results.getString("COLUMN_NAME"), quoted);
                final String primaryKeyName = quoted(results.getString("PK_NAME"), quoted);
                final int keySequence = Integer.parseInt(results.getString("KEY_SEQ"));

                primaryKey = table.getPrimaryKey();
                if (primaryKey == null) {
                    primaryKey = new PrimaryKey(table, primaryKeyName);
                }

                Column column = table.getColumn(columnName);
                //retrieve column
                if (column == null) {
                    retrieveColumns(table, columnName, retrieveRule);
                    column = table.getColumn(columnName);
                }
                // Register primary key information
                if (column != null) {
                    column.setPartOfPrimaryKey(true);
                    final IndexColumn indexColumn = new IndexColumn(primaryKey, column);
                    indexColumn.setSortSequence(IndexColumnSortSequence.ascending);
                    indexColumn.setIndexOrdinalPosition(keySequence);
                    primaryKey.addColumn(indexColumn);
                }

                table.setPrimaryKey(primaryKey);
            }

            return primaryKey;
        } catch (final SQLException ex) {
            throw new UuDBException(ex, "Could not retrieve primary keys for table " + table);
        } finally {
            if (results != null) {
                try {
                    results.close();
                } catch (SQLException ex) {
                }
            }
        }
    }

    public Set<Table> retrieveTables(final String catalogName,
            String schemaName,
            String tableNamePattern,
            final Collection<TableType> tableTypes,
            final long retrieveRule)
            throws UuDBException {

        boolean quoted = RetrieveRule.QUOTED == (RetrieveRule.QUOTED & retrieveRule);
        boolean regex = RetrieveRule.REGEX == (RetrieveRule.REGEX & retrieveRule);
        Pattern pattern = null;
        Set<Table> tables = new HashSet<Table>();
        MetadataResultSet results = null;
        if (tableNamePattern == null || tableNamePattern.isEmpty()) {
            tableNamePattern = null;
            regex = false;
        } else if (regex) {
            pattern = Pattern.compile(tableNamePattern);
            tableNamePattern = null;
        } else {
            tableNamePattern = unquoted(tableNamePattern);
        }

        try {
            results = new MetadataResultSet(getMetaData().getTables(unquoted(catalogName),
                    unquoted(schemaName),
                    tableNamePattern,
                    toStrings(tableTypes)));

            while (results.next()) {
                // "TABLE_CAT", "TABLE_SCHEM"
                String tableName = results.getString("TABLE_NAME");
                if (regex) {
                    Matcher matcher = pattern.matcher(tableName);
                    if (!matcher.matches()) {
                        continue;
                    }
                }

                tableName = quoted(tableName, quoted);
                final TableType tableType = results.getEnum("TABLE_TYPE", TableType.unknown);
                final String remarks = results.getString("REMARKS");

                String tableCatalogName = quoted(results.getString("TABLE_CAT"), quoted);
                String tableSchema = quoted(results.getString("TABLE_SCHEM"), quoted);

                //final Schema schema = new Schema(catalogName, schemaName);
                final Schema schema = new Schema(tableCatalogName, tableSchema);

                final Table table;
                if (tableType == TableType.view) {
                   View view = new View(schema, tableName);
                   table=view;
                   table.setType(TableType.view);
                } else {
                    table = new Table(schema, tableName);
                    table.setType(TableType.table);
                }
                table.setRemarks(remarks);
                tables.add(table);
            }
        } catch (SQLException ex) {
            throw new UuDBException(ex, "");
        } finally {
            if (results != null) {
                try {
                    results.close();
                } catch (SQLException ex) {
                }
            }
        }

        return tables;
    }

    public Set<View> retrieveViews(final String catalogName,
            String schemaName,
            final String tableNamePattern,
            final long retrieveRule)
            throws UuDBException {

        final Collection<TableType> tableTypes = Collections.singleton(TableType.view);
        Set<Table> tables = retrieveTables(catalogName, schemaName, tableNamePattern, tableTypes, retrieveRule);
        Set<View> views = new HashSet<View>();
        for (Table table : tables) {
            views.add((View) table);
        }
        return views;
    }

    private void createForeignKeys(final Table table,final MetadataResultSet results, final NamedObjectList<ForeignKey> foreignKeys, final long retrieveRule)
            throws UuDBException {
        boolean quoted = RetrieveRule.QUOTED == (RetrieveRule.QUOTED & retrieveRule);
        try {
            while (results.next()) {
                String foreignKeyName = quoted(results.getString("FK_NAME"), quoted);
                if (Utility.isBlank(foreignKeyName)) {
                    foreignKeyName = UNKNOWN;
                }

                final String pkTableCatalogName = quoted(results.getString("PKTABLE_CAT"), quoted);
                final String pkTableSchemaName = quoted(results.getString("PKTABLE_SCHEM"), quoted);
                final String pkTableName = quoted(results.getString("PKTABLE_NAME"), quoted);
                final String pkColumnName = quoted(results.getString("PKCOLUMN_NAME"), quoted);

                final String fkTableCatalogName = quoted(results.getString("FKTABLE_CAT"), quoted);
                final String fkTableSchemaName = quoted(results.getString("FKTABLE_SCHEM"), quoted);
                final String fkTableName = quoted(results.getString("FKTABLE_NAME"), quoted);
                final String fkColumnName = quoted(results.getString("FKCOLUMN_NAME"), quoted);

                ForeignKey foreignKey = foreignKeys.lookup(foreignKeyName);
                if (foreignKey == null) {
                    foreignKey = new ForeignKey(table,foreignKeyName);

                }

                final int keySequence = results.getInt("KEY_SEQ", 0);
                final int updateRule = results.getInt("UPDATE_RULE", ForeignKeyUpdateRule.unknown.getId());
                final int deleteRule = results.getInt("DELETE_RULE", ForeignKeyUpdateRule.unknown.getId());
                final int deferrability = results.getInt("DEFERRABILITY", ForeignKeyDeferrability.unknown.getId());

                final Column pkColumn = lookupOrCreateColumn(pkTableCatalogName,
                        pkTableSchemaName,
                        pkTableName,
                        pkColumnName);
                final Column fkColumn = lookupOrCreateColumn(fkTableCatalogName,
                        fkTableSchemaName,
                        fkTableName,
                        fkColumnName);
                // Make a direct connection between the two columns
                if (pkColumn != null && fkColumn != null) {
                    foreignKey.addColumnReference(keySequence, pkColumn, fkColumn);
                    foreignKey.setUpdateRule(ForeignKeyUpdateRule.valueOf(updateRule));
                    foreignKey.setDeleteRule(ForeignKeyUpdateRule.valueOf(deleteRule));
                    foreignKey.setDeferrability(ForeignKeyDeferrability.valueOf(deferrability));
                    foreignKey.addAttributes(results.getAttributes());
                    foreignKey.setReferenceSchema(pkColumn.getSchema().getFullName());
                    foreignKey.setReferenceTable(fkColumn.getSchema().getFullName());
                    fkColumn.setReferencedColumn(pkColumn);
                    pkColumn.getParent().addForeignKey(foreignKey);
                    fkColumn.getParent().addForeignKey(foreignKey);
                }
                foreignKeys.add(foreignKey);
            }
        } catch (SQLException ex) {
            throw new UuDBException(ex, "");
        } finally {
            if (results != null) {
                try {
                    results.close();
                } catch (SQLException ex) {
                }
            }
        }
    }

    private void createIndices(final Table table, String indexPatternName, final MetadataResultSet results, final long retrieveRule) throws UuDBException {
        boolean quoted = RetrieveRule.QUOTED == (RetrieveRule.QUOTED & retrieveRule);
        Pattern pattern = null;
        boolean regex = RetrieveRule.REGEX == (RetrieveRule.REGEX & retrieveRule);
        if (indexPatternName == null || indexPatternName.isEmpty()) {
            indexPatternName = null;
            regex = false;
        } else if (regex) {
            pattern = Pattern.compile(indexPatternName);
            indexPatternName = null;
        } else {
            indexPatternName = unquoted(indexPatternName);
        }
        try {
            while (results.next()) {
                // "TABLE_CAT", "TABLE_SCHEM", "TABLE_NAME"
                String indexName = results.getString("INDEX_NAME");
                if (regex) {
                    Matcher matcher = pattern.matcher(indexName);
                    if (!matcher.matches()) {
                        continue;
                    }
                }
                indexName = quoted(indexName, quoted);
                if (Utility.isBlank(indexName)) {
                    indexName = UNKNOWN;
                }
                final String columnName = quoted(results.getString("COLUMN_NAME"), quoted);
                if (Utility.isBlank(columnName)) {
                    continue;
                }

                Index index = table.getIndex(indexName);
                if (index == null) {
                    index = new Index(table, indexName);
                }

                final boolean uniqueIndex = !results.getBoolean("NON_UNIQUE");
                final int type = results.getInt("TYPE", IndexType.unknown.getId());
                final int ordinalPosition = results.getInt("ORDINAL_POSITION", 0);
                final IndexColumnSortSequence sortSequence = IndexColumnSortSequence.valueOfFromCode(results.getString("ASC_OR_DESC"));
                final int cardinality = results.getInt("CARDINALITY", 0);
                final int pages = results.getInt("PAGES", 0);

                final Column column = table.getColumn(columnName);
                if (column != null) {
                    column.setPartOfUniqueIndex(uniqueIndex);
                    final IndexColumn indexColumn = new IndexColumn(index, column);
                    indexColumn.setIndexOrdinalPosition(ordinalPosition);
                    indexColumn.setSortSequence(sortSequence);
                    //
                    index.addColumn(indexColumn);
                    index.setUnique(uniqueIndex);
                    index.setType(IndexType.valueOf(type));
                    index.setCardinality(cardinality);
                    index.setPages(pages);
                    index.addAttributes(results.getAttributes());
                }
                table.addIndex(index);
            }
        } catch (SQLException ex) {
            throw new UuDBException(ex, "");
        } finally {
            if (results != null) {
                try {
                    results.close();
                } catch (SQLException ex) {
                }
            }
        }
    }

    private Column lookupOrCreateColumn(final Table table, final String columnName) {
        Column column = null;
        if (table != null) {
            column = table.getColumn(columnName);
        }
        if (column == null) {
            column = new Column(table, columnName);
        }
        return column;
    }

    private Column lookupOrCreateColumn(final String catalogName,
            final String schemaName,
            final String tableName,
            final String columnName) throws UuDBException {
        final boolean supportsCatalogs = supportCatalog();
        Column column = null;
        final Schema schema = new Schema(supportsCatalogs ? catalogName : null, schemaName);
        Table table = new Table(schema, tableName);
        column = new Column(table, columnName);
        table.addColumn(column);

        return column;
    }

    private void retrieveIndices1(final Table table, String indexPatternName, final boolean unique, final long retrieveRule) throws UuDBException {
        MetadataResultSet results = null;

        try {
            results = new MetadataResultSet(getMetaData().getIndexInfo(unquoted(table.getSchema().getCatalogName()),
                    unquoted(table.getSchema().getName()),
                    unquoted(table.getName()),
                    unique,
                    true/* approximate */));
            createIndices(table, indexPatternName, results, retrieveRule);
        } catch (final SQLException ex) {
            throw new UuDBException(ex, "Could not retrieve indices for table " + table);
        } finally {
            if (results != null) {
                try {
                    results.close();
                } catch (SQLException ex) {
                }
            }
        }
    }

    private void retrieveIndices2(final Table table, final String indexPatternName, final boolean unique, final long retrieveRule) throws UuDBException {
        MetadataResultSet results = null;
        try {
            if (Character.isDigit(table.getName().charAt(0))
                    || table.getName().indexOf('-') >= 0
                    || table.getName().length() != table.getName().getBytes().length) {
                //System.out.println(table);
                results = new MetadataResultSet(getMetaData().getIndexInfo(null, null, quoted(table.getName()), unique, true/* approximate */));
                createIndices(table, indexPatternName, results, retrieveRule);
                return;
            }

            results = new MetadataResultSet(getMetaData().getIndexInfo(null, null, table.getName(), unique, true/* approximate */));
            createIndices(table, indexPatternName, results, retrieveRule);
        } catch (final SQLException ex) {
            throw new UuDBException(ex, "Could not retrieve indices for table " + table);
        } finally {
            if (results != null) {
                try {
                    results.close();
                } catch (SQLException ex) {
                }
            }
        }
    }

//    public void retrieveTableColumnPrivileges(final Column column, final long retrieveRule) throws UuDBException {
//        MetadataResultSet results = null;
//        final Table table = column.getParent();
//        boolean quoted = RetrieveRule.QUOTED == (RetrieveRule.QUOTED & retrieveRule);
//        try {
//            results = new MetadataResultSet(getMetaData().getColumnPrivileges(
//                    unquoted(table.getSchema().getCatalogName()),
//                    unquoted(table.getSchema().getName()),
//                    unquoted(table.getName()),
//                    unquoted(column.getName())));
//
//            while (results.next()) {
//                final String catalogName = quoted(results.getString("TABLE_CAT"), quoted);
//                final String schemaName = quoted(results.getString("TABLE_SCHEM"), quoted);
//                final String tableName = quoted(results.getString("TABLE_NAME"), quoted);
//                final String columnName = quoted(results.getString("COLUMN_NAME"), quoted);
//                final String privilegeName = results.getString("PRIVILEGE");
//                final String grantor = results.getString("GRANTOR");
//                final String grantee = results.getString("GRANTEE");
//                final boolean isGrantable = results.getBoolean("IS_GRANTABLE");
//
//                Privilege<Column> columnPrivilege = column.getPrivilege(privilegeName);
//                if (columnPrivilege == null) {
//                    columnPrivilege = new Privilege<Column>(column, quoted(privilegeName, quoted));
//                }
//                columnPrivilege.addGrant(grantor, grantee, isGrantable);
//                columnPrivilege.addAttributes(results.getAttributes());
//                column.addPrivilege(columnPrivilege);
//            }
//        } catch (final SQLException ex) {
//            throw new UuDBException(ex, "");
//        } finally {
//            if (results != null) {
//                try {
//                    results.close();
//                } catch (SQLException ex) {
//                }
//            }
//        }
//    }

//    public void retrieveTablePrivileges(final Table table, final long retrieveRule) throws UuDBException {
//        MetadataResultSet results = null;
//        try {
//            results = new MetadataResultSet(getMetaData().getTablePrivileges(
//                    unquoted(table.getSchema().getCatalogName()),
//                    unquoted(table.getSchema().getName()),
//                    unquoted(table.getName())));
//            while (results.next()) {
//
//                final String catalogName = quoted(results.getString("TABLE_CAT"));
//                final String schemaName = quoted(results.getString("TABLE_SCHEM"));
//                final String tableName = quoted(results.getString("TABLE_NAME"));
//
//                final String privilegeName = results.getString("PRIVILEGE");
//                final String grantor = results.getString("GRANTOR");
//                final String grantee = results.getString("GRANTEE");
//                final boolean isGrantable = results.getBoolean("IS_GRANTABLE");
//
//                Privilege<Table> tablePrivilege = table.getPrivilege(privilegeName);
//                if (tablePrivilege == null) {
//                    tablePrivilege = new Privilege<Table>(table, privilegeName);
//                }
//                tablePrivilege.addGrant(grantor, grantee, isGrantable);
//                tablePrivilege.addAttributes(results.getAttributes());
//
//                table.addPrivilege(tablePrivilege);
//
//            }
//        } catch (final Exception e) {
//            LOGGER.error( "Could not retrieve table privileges", e);
//        } finally {
//            if (results != null) {
//                try {
//                    results.close();
//                } catch (SQLException ex) {
//                }
//            }
//        }
//    }
}
