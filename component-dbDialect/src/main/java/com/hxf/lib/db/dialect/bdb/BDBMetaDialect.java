package com.hxf.lib.db.dialect.bdb;

import com.hxf.lib.db.dialect.ProductAnnotation;
import com.hxf.lib.db.dialect.def.DefaultMetaDialect;
import com.hxf.lib.db.metamodel.DatabaseInfo;

/**
 *
 * @author yd
 */
@ProductAnnotation(productName = "BDB")
public class BDBMetaDialect extends DefaultMetaDialect {

    @Override
    protected String getSchemaInfomationFileName() {
        return "/information/schema/INFORMATION_SCHEMA.bdb_12c.properties";
    }

//    @Override
//    public List<String> getDBCharSet(Connection conn) throws UuDBException {
//
//        String vSQL = "PRAGMA encoding";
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
        return "bdb_12c_types.properties";
    }

    @Override
    protected String getJava2JdbcFileName() {
        return "bdb_12c_java2jdbc_types.properties";
    }

    @Override
    protected String getJdbc2JavaFileName() {
        return "bdb_12c_jdbc2java_types.properties";
    }

    @Override
    protected String getKeywordsFileName() {
        return "/keywords/bdb_12c_keywords.txt";
    }

    @Override
    protected String getSystemFunctionsFileName() {
        return "/functions/bdb_12c_system_functions.xml";
    }

    @Override
    public DatabaseInfo resolveDatabaseInfo() {
        DatabaseInfo dbInfo = new DatabaseInfo();
        dbInfo.setProductName("BDB");
        dbInfo.setMajorVersion(12);
        dbInfo.setMinorVersion(0);
        return dbInfo;
    }

    @Override
    public boolean supportSequence() {
        return true;
    }

    @Override
    public boolean supportSynonym() {
        return true;
    }

    @Override
    public boolean supportTriger() {
        return true;
    }

    @Override
    public boolean supportCatalog() {
        return true;
    }

    @Override
    public boolean supportSchema() {
        return true;
    }

//    @Override
//    public Sequence getSequence(Connection conn, final String sequenceName) throws UuDBException {
//        throw new UnsupportedOperationException("Not supported yet.");
//    }
//
//    @Override
//    public Collection<Sequence> getSequences(Connection conn) throws UuDBException {
//        throw new UnsupportedOperationException("Not supported yet.");
//    }

    @Override
    public String getInformationSchemaSQL(String key) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
