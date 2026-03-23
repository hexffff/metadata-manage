package com.hxf.lib.db.dialect.postgresql;

import com.hxf.lib.db.dialect.ProductAnnotation;
import com.hxf.lib.db.dialect.def.DefaultMetaDialect;
import com.hxf.lib.db.metamodel.UuDBException;
import com.hxf.lib.db.metamodel.DatabaseInfo;
import com.hxf.lib.db.metamodel.Schema;
import com.hxf.lib.db.metamodel.Sequence;
import com.hxf.lib.db.metamodel.Schema;

import java.sql.Connection;
import java.util.Collection;

/**
 *
 * @author yd
 */
@ProductAnnotation(productName = "PostgreSQL")
public class PostgreSQLMetaDialect extends DefaultMetaDialect {

    @Override
    protected String getSchemaInfomationFileName() {
        return "/information/schema/INFORMATION_SCHEMA.postgresql.properties";
    }

//    @Override
//    public List<String> getDBCharSet(Connection conn) throws UuDBException {
//
//        String vSQL = "select pg_encoding_to_char(encoding) from pg_database where datname = '";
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
        return "postgresql_9_types.properties";
    }

    @Override
    protected String getJava2JdbcFileName() {
        return "postgresql_9_java2jdbc_types.properties";
    }

    @Override
    protected String getJdbc2JavaFileName() {
        return "postgresql_9_jdbc2java_types.properties";
    }

    protected String getKeywordsFileName() {
        return "/keywords/postgresql_9_keywords.txt";
    }

    protected String getSystemFunctionsFileName() {
        return "/functions/postgresql_9_system_functions.xml";
    }

    @Override
    public DatabaseInfo resolveDatabaseInfo() {
        DatabaseInfo databaseInfo = new DatabaseInfo();
        databaseInfo.setProductName("PostgreSQL");
        databaseInfo.setMajorVersion(9);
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

    public Sequence getSequence(Connection conn, final String sequenceName) throws UuDBException {
        return null;
    }

    public Collection<Sequence> getSequences(Connection conn) throws UuDBException {
        return null;
    }

    @Override
    public String getInformationSchemaSQL(String key) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public Schema getDefaultSchema(Connection conn) throws UuDBException {
        return null;
    }

    public String getDefaultSchemaName(final Connection conn)
            throws UuDBException {
        Schema schema = getDefaultSchema(conn);
        if (schema != null) {
            return schema.getName();
        }
        return null;
    }
}
