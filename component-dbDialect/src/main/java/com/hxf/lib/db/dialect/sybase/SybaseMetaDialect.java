package com.hxf.lib.db.dialect.sybase;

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
@ProductAnnotation(productName = "Adaptive Server Enterprise")
public class SybaseMetaDialect extends DefaultMetaDialect {

    @Override
    protected String getSchemaInfomationFileName() {
        return "/information/schema/INFORMATION_SCHEMA.sybase.properties";
    }

//    @Override
//    public List<String> getDBCharSet(Connection conn) throws UuDBException {
//
//        String vSQL = "sp_configure 'default char'";
//        QueryRunner runner = new QueryRunner();
//        String charset = null;
//
//        try {
//            charset = runner.query(conn, vSQL, new ScalarHandler<String>(4));
//            if (charset != null) {
//                charset = charset.trim();
//                vSQL = "select name from master.dbo.syscharsets where id =" + charset;
//            } else {
//                //如果取不到默认编码，则将iso_1作为默认编码
//                vSQL = "select name from master.dbo.syscharsets where id =1";
//            }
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
        return "sybase_ase157_types.properties";
    }

    @Override
    protected String getJava2JdbcFileName() {
        return "sybase_ase157_java2jdbc_types.properties";
    }

    @Override
    protected String getJdbc2JavaFileName() {
        return "sybase_ase157_jdbc2java_types.properties";
    }

    protected String getKeywordsFileName() {
        return "/keywords/sybase_ase157_keywords.txt";
    }

    protected String getSystemFunctionsFileName() {
        return "/functions/sybase_ase157_system_functions.xml";
    }

    @Override
    public DatabaseInfo resolveDatabaseInfo() {
        DatabaseInfo databaseInfo = new DatabaseInfo();
        databaseInfo.setProductName("Adaptive Server Enterprise");
        databaseInfo.setMajorVersion(0);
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

    public String urlWithCharset(String url, String charSet) throws UuDBException {
        if (charSet == null || charSet.isEmpty()) {
            return url;
        }
        if (url.toLowerCase().matches(".*\\?charset=.*")) {
            int begin = url.toLowerCase().indexOf("?charset=");
            String ssss = url.substring(begin);
            String s = "";
            if (ssss.indexOf("&") != -1) {
                s = ssss.substring(ssss.indexOf("&"));
            }
            return url.substring(0, begin) + "?charset=" + charSet + s;
        } else {
            return url + "?charset=" + charSet;
        }
    }

    public Sequence getSequence(Connection conn, final String sequenceName) throws UuDBException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public Collection<Sequence> getSequences(Connection conn) throws UuDBException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String getInformationSchemaSQL(String key) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
