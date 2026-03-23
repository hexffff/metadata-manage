package com.hxf.lib.db.dialect.def;


import com.hxf.lib.db.constants.DatabaseObject;
import com.hxf.lib.db.dialect.DBServices;
import com.hxf.lib.db.dialect.MetaDialect;
import com.hxf.lib.db.metamodel.ColumnDataType;
import com.hxf.lib.db.metamodel.Schema;
import com.hxf.lib.db.metamodel.UuDBException;

import java.io.Serializable;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

abstract class AbstractRetriever implements Serializable {

    private final Connection connection;
    private final MetaDialect metaDialect;
    static final String UNKNOWN = "<unknown>";

    public static List<String> readResultsVector(final ResultSet results)
            throws SQLException {
        final List<String> values = new ArrayList<String>();
        try {
            while (results.next()) {
                final String value = results.getString(1);
                values.add(value);
            }
        } finally {
            results.close();
        }

        return values;
    }

    public AbstractRetriever(final Connection connection) throws UuDBException {
        this.connection = connection;
        this.metaDialect = DBServices.instance().lookup(connection, MetaDialect.class);
    }

    public AbstractRetriever(final Connection connection, final MetaDialect metaDialect) {
        this.connection = connection;
        this.metaDialect = metaDialect;
    }

    public MetaDialect getMetaDialect() {
        return metaDialect;
    }
    
    public Connection getConnection() {
        return connection;
    }

    public DatabaseMetaData getMetaData() throws SQLException {
        return connection.getMetaData();
    }

    public boolean belongsToSchema(final DatabaseObject dbObject,
            final String catalogName,
            final String schemaName) throws UuDBException {
        if (dbObject == null) {
            return false;
        }
        final String dbObjectCatalogName = dbObject.getSchema().getCatalogName();
        final String dbObjectSchemaName = dbObject.getSchema().getName();
        return equal(dbObjectCatalogName, catalogName) && equal(dbObjectSchemaName, schemaName);
    }

    public ColumnDataType lookupOrCreateColumnDataType(final Schema schema, final int jdbcType, final String jdbcTypeNmae) throws UuDBException {
        MetaDialect metaDialect = DBServices.instance().lookup(connection, MetaDialect.class);
        Collection<ColumnDataType> columnDataTypes = metaDialect.getColumnDataTypes(jdbcTypeNmae);
        ColumnDataType columnDataType;
        if (columnDataTypes == null || columnDataTypes.isEmpty()) {
            columnDataType = new ColumnDataType(schema, jdbcTypeNmae);
            columnDataType.setJdbcType(jdbcType);
        } else {
            columnDataType = columnDataTypes.iterator().next();
        }
        return columnDataType;

    }


    public ColumnDataType lookupOrCreateColumnDataType(final int jdbcType) throws UuDBException {
        MetaDialect metaDialect = DBServices.instance().lookup(connection, MetaDialect.class);
        Collection<ColumnDataType> columnDataTypes = metaDialect.getColumnDataTypes(jdbcType);
        if (columnDataTypes != null && !columnDataTypes.isEmpty()) {
            return columnDataTypes.iterator().next();
        }
        return null;
    }

    public String getInformationSchemaSQL(String key) throws UuDBException {
        MetaDialect metaDialect = DBServices.instance().lookup(connection, MetaDialect.class);
        return metaDialect.getInformationSchemaSQL(key);
    }

    public boolean supportCatalog() throws UuDBException {
        return metaDialect.supportCatalog();
    }

    public boolean supportSchema() throws UuDBException {
        MetaDialect metaDialect = DBServices.instance().lookup(connection, MetaDialect.class);
        return metaDialect.supportSchema();
    }

    public String quoted(final String name) throws UuDBException {
        if (name == null || name.isEmpty()) {
            return name;
        }
        return metaDialect.quote(name);
    }

    public String quoted(final String name, final boolean quoted) throws UuDBException {
        if (!quoted) {
            return name;
        }
        return quoted(name);
    }

    public String unquoted(final String name) throws UuDBException {
        if (name == null || name.length() <= 2) {
            return name;
        }
        return metaDialect.unquote(name);
    }

    public String unquoted1(final String name) throws UuDBException {
        if (name == null || name.length() <= 2) {
            return name;
        }
        char q = metaDialect.openQuote();
        if (name.charAt(0) == q) {
            return metaDialect.unquote(name);
        } else {
            return name;
        }
    }

    public boolean equal(String aName, String bName) throws UuDBException {
        if ("".equals(aName)) {
            aName = null;
        }
        if ("".equals(bName)) {
            bName = null;
        }
        if (aName == null && bName == null) {
            return true;
        } else if (aName == null || bName == null) {
            return false;
        }
        aName = unquoted1(aName);
        bName = unquoted1(bName);
        return aName.equals(bName);
    }
}
