package com.hxf.lib.db.dialect.sqlite;

import com.hxf.lib.db.dialect.ProductAnnotation;
import com.hxf.lib.db.dialect.def.DefaultMetaDialect;
import com.hxf.lib.db.metamodel.UuDBException;
import com.hxf.lib.db.metamodel.DatabaseInfo;
import com.hxf.lib.db.metamodel.Sequence;

import java.sql.Connection;
import java.util.Collection;

/**
 *
 * @author yd
 */
@ProductAnnotation(productName = "SQLite")
public class SQLiteMetaDialect extends DefaultMetaDialect {

    @Override
    protected String getSchemaInfomationFileName() {
        return "/information/schema/INFORMATION_SCHEMA.sqlite_38.properties";
    }

//    @Override
//    public List<String> getDBCharSet(Connection conn) throws UuDBException {
//
//        List<String> list = new ArrayList<String>();
//        List<Charset> charSets = CharsetUtilities.getCommonCharsets();
//        for (Charset charSet : charSets) {
//            list.add(charSet.getName());
//        }
//        return list;
//    }

    @Override
    protected String getJdbcTypeFileName() {
        return "sqlite_38_jdbc2java_types.properties";
    }

    @Override
    protected String getJava2JdbcFileName() {
        return "sqlite_38_java2jdbc_types.properties";
    }

    @Override
    protected String getJdbc2JavaFileName() {
        return "sqlite_38_types.properties";
    }

    protected String getKeywordsFileName() {
        return "/keywords/sqlite_38_keywords.txt";
    }

    protected String getSystemFunctionsFileName() {
        return "/functions/sqlite_38_system_functions.xml";
    }

    @Override
    public DatabaseInfo resolveDatabaseInfo() {
        DatabaseInfo databaseInfo = new DatabaseInfo();
        databaseInfo.setProductName("SQLite");
        databaseInfo.setMajorVersion(3);
        databaseInfo.setMinorVersion(8);
        return databaseInfo;
    }

    public boolean supportSequence() {
        return false;
    }

    public boolean supportSynonym() {
        return false;
    }

    public boolean supportTriger() {
        return false;
    }

    public boolean supportCatalog() {
        return false;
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
}
