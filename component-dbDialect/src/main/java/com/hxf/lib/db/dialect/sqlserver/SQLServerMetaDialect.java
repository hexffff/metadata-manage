package com.hxf.lib.db.dialect.sqlserver;

import com.hxf.lib.db.dialect.ProductAnnotation;
import com.hxf.lib.db.dialect.def.DefaultMetaDialect;
import com.hxf.lib.db.metamodel.UuDBException;
import com.hxf.lib.db.metamodel.DatabaseInfo;
import com.hxf.lib.db.metamodel.Schema;
import com.hxf.lib.db.metamodel.Sequence;
import com.hxf.lib.db.metamodel.Schema;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.ScalarHandler;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collection;

/**
 *
 * @author yd
 */
@ProductAnnotation(productName = "Microsoft SQL Server")
public class SQLServerMetaDialect extends DefaultMetaDialect {

    @Override
    protected String getSchemaInfomationFileName() {
        return "/information/schema/INFORMATION_SCHEMA.sqlserver_2012.properties";
    }

//    @Override
//    public List<String> getDBCharSet(Connection conn) throws UuDBException {
//
//        String vSQL = "SELECT CAST(SERVERPROPERTY('Collation') AS VARCHAR) as zfj";
//        QueryRunner runner = new QueryRunner();
//        String charset = null;
//
//        try {
//            charset = runner.query(conn, vSQL, new ScalarHandler<String>());
//        } catch (SQLException ex) {
//            throw new UuDBException(ex, "Error : MetaDialect.getDBCharSet");
//        }
//        if (charset != null) {
//            return Collections.singletonList(charset);
//        }
//        return Collections.EMPTY_LIST;
//    }

    @Override
    protected String getJdbcTypeFileName() {
        return "sqlserver_2012_types.properties";
    }

    @Override
    protected String getJava2JdbcFileName() {
        return "sqlserver_2012_java2jdbc_types.properties";
    }

    @Override
    protected String getJdbc2JavaFileName() {
        return "sqlserver_2012_jdbc2java_types.properties";
    }

    protected String getKeywordsFileName() {
        return "/keywords/sqlserver_2012_keywords.txt";
    }

    protected String getSystemFunctionsFileName() {
        return "/functions/sqlserver_2012_system_functions.xml";
    }

    @Override
    public DatabaseInfo resolveDatabaseInfo() {
        DatabaseInfo databaseInfo = new DatabaseInfo();
        databaseInfo.setProductName("Microsoft SQL Server");
        databaseInfo.setMajorVersion(2012);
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

    public char openQuote() {
        return '[';
    }

    public char closeQuote() {
        return ']';
    }

    public Sequence getSequence(Connection conn, final String sequenceName) throws UuDBException {
        return null;
    }

    public Collection<Sequence> getSequences(Connection conn) throws UuDBException {
        return null;
    }

    @Override
    public Schema getDefaultSchema(Connection conn) throws UuDBException {
        try {
            String schemaSQL = "SELECT SCHEMA_NAME()";
            String schema = new QueryRunner().query(conn, schemaSQL, new ScalarHandler<String>());
            return getSchema(conn, schema);
        } catch (SQLException ex) {
            throw new UuDBException(ex, "MetaDialect.getDefaultSchema Failed.");
        }
    }

//    @Override
//    public void setDefaultSchema(Connection conn, String name) throws UuDBException {
//        try {
//            String schemaSQL = "ALTER USER dbo WITH DEFAULT_SCHEMA=" + unquote(name);
//            new QueryRunner().update(schemaSQL);
//        } catch (SQLException ex) {
//            throw new UuDBException(ex, "MetaDialect.setDefaultSchema Failed.");
//        }
//    }

    @Override
    public String getInformationSchemaSQL(String key) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
