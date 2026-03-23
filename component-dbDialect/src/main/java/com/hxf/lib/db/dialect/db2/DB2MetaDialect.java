package com.hxf.lib.db.dialect.db2;

import com.hxf.lib.db.dialect.ProductAnnotation;
import com.hxf.lib.db.dialect.def.DefaultMetaDialect;
import com.hxf.lib.db.metamodel.UuDBException;
import com.hxf.lib.db.metamodel.DatabaseInfo;
import com.hxf.lib.db.metamodel.Schema;
import com.hxf.lib.db.metamodel.Schema;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.ScalarHandler;

import java.sql.Connection;
import java.sql.SQLException;

/**
 *
 * @author yd
 */
@ProductAnnotation(productName = "DB2")
public class DB2MetaDialect extends DefaultMetaDialect {

    @Override
    protected String getSchemaInfomationFileName() {
        return "/information/schema/INFORMATION_SCHEMA.db2_400.properties";
    }

//    @Override
//    public List<String> getDBCharSet(Connection conn) throws UuDBException {
//        return Collections.EMPTY_LIST;
//    }

    @Override
    protected String getJdbcTypeFileName() {
        return "db2_400_types.properties";
    }

    @Override
    protected String getJava2JdbcFileName() {
        return "db2_400_java2jdbc_types.properties";
    }

    @Override
    protected String getJdbc2JavaFileName() {
        return "db2_400_jdbc2java_types.properties";
    }

    protected String getKeywordsFileName() {
        return "/keywords/db2_400_keywords.txt";
    }

    protected String getSystemFunctionsFileName() {
        return "/functions/db2_400_system_functions.xml";
    }

    @Override
    public DatabaseInfo resolveDatabaseInfo() {
        DatabaseInfo databaseInfo = new DatabaseInfo();
        databaseInfo.setProductName("DB2");
        databaseInfo.setMajorVersion(400);
        databaseInfo.setMinorVersion(0);
        return databaseInfo;
    }

    public boolean supportSequence() {
        return true;
    }

    public boolean supportSynonym() {
        return true;
    }

    public boolean supportTriger() {
        return true;
    }

    public boolean supportCatalog() {
        return true;
    }

    @Override
    public boolean supportSchema() {
        return true;
    }

    @Override
    public String getInformationSchemaSQL(String key) {
        throw new UnsupportedOperationException("Not supported yet.");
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
    public String unquote(String name) {
        if (name == null || name.length() < 2) {
            return name;
        }

        if (name.charAt(0) == openQuote() && name.charAt(name.length() - 1) == closeQuote()) {
            name = name.substring(1, name.length() - 1);
        } else {
            name = name.toUpperCase();
        }
        return name;
    }
    
    @Override
    public Schema getDefaultSchema(Connection conn) throws UuDBException {
        try {
            String schemaSQL = "values current schema";
            String schema = new QueryRunner().query(conn, schemaSQL, new ScalarHandler<String>());
            return getSchema(conn, schema);
        } catch (SQLException ex) {
            throw new UuDBException(ex, "MetaDialect.getDefaultSchema Failed.");
        }
    }
    
//    @Override
//    public void setDefaultSchema(Connection conn, String name) throws UuDBException {
//        try {
//            String schemaSQL = "SET SCHEMA \'" + unquote(name) + "\'";
//            new QueryRunner().update(schemaSQL);
//        } catch (SQLException ex) {
//            throw new UuDBException(ex, "MetaDialect.setDefaultSchema Failed.");
//        }
//    }
}
