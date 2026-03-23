package com.hxf.lib.db.dialect.teradata;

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
 * @author yd
 */
@ProductAnnotation(productName = "Teradata")
public class TeradataMetaDialect extends DefaultMetaDialect {

    @Override
    protected String getSchemaInfomationFileName() {
        return "/information/schema/INFORMATION_SCHEMA.teradata.properties";
    }

//    @Override
//    public List<String> getDBCharSet(Connection conn) throws UuDBException {
//        throw new UnsupportedOperationException("Not supported yet.");
//    }

    @Override
    protected String getJdbcTypeFileName() {
        return "teradata_14_types.properties";
    }

    @Override
    protected String getJava2JdbcFileName() {
        return "teradata_14_java2jdbc_types.properties";
    }

    @Override
    protected String getJdbc2JavaFileName() {
        return "teradata_14_jdbc2java_types.properties";
    }

    protected String getKeywordsFileName() {
        return "/keywords/teradata_14_keywords.txt";
    }

    protected String getSystemFunctionsFileName() {
        return "/functions/teradata_14_system_functions.xml";
    }

    @Override
    public DatabaseInfo resolveDatabaseInfo() {
        DatabaseInfo databaseInfo = new DatabaseInfo();
        databaseInfo.setProductName("Teradata");
        databaseInfo.setMajorVersion(12);
        databaseInfo.setMinorVersion(0);
        return databaseInfo;
    }

    /*
     * catalog should be null because no catalog is supported in Teradata
     */
    public boolean supportCatalog() {
        return false;
    }

    @Override
    public boolean supportSchema() {
        return true;
    }

    public boolean supportSequence() {
        return true;
    }

    public boolean supportSynonym() {
        return false;
    }

    public boolean supportTriger() {
        return false;
    }

    /*
     * http://developer.teradata.com/blog/tomnolan/2012/03/how-to-determine-or-switch-the-current-database-using-the-teradata-jdbc-driver
     */
    @Override
    public Schema getDefaultSchema(Connection conn) throws UuDBException {
        try {
            String schemaSQL = "help session";
            String schema = new QueryRunner().query(conn, schemaSQL, new ScalarHandler<String>(5));
            return getSchema(conn, schema);
        } catch (SQLException ex) {
            throw new UuDBException(ex, "MetaDialect.getDefaultSchema Failed.");
        }
    }

//    @Override
//    public void setDefaultSchema(Connection conn, String name) throws UuDBException {
//        try {
//            String schemaSQL = "database  " + unquote(name);
//            new QueryRunner().update(schemaSQL);
//        } catch (SQLException ex) {
//            throw new UuDBException(ex, "MetaDialect.setDefaultSchema Failed.");
//        }
//    }

    /*
     * http://forums.teradata.com/forum/database/parse-and-validate-select-statement
     * http://forums.teradata.com/forum/tools/sql-syntax-checker
     */
    public boolean validateSQL(final Connection conn, final String sqlString) throws UuDBException {
        try {
            conn.prepareStatement(sqlString);
        } catch (Exception e) {
            return false;
        }

        return true;
    }

    public boolean validateDQL(final Connection conn, final String sqlString) throws UuDBException {
        try {
            conn.prepareStatement(sqlString);
        } catch (Exception e) {
            return false;
        }

        return true;
    }

    public boolean validateDDL(final Connection conn, final String sqlString) throws UuDBException {
        return true;
    }

    public boolean validateDML(final Connection conn, final String sqlString) throws UuDBException {
        return true;
    }

    @Override
    public String getInformationSchemaSQL(String key) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
