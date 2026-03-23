package com.hxf.lib.db.dialect.mysql;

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
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Collection;

/**
 *
 * @author yd
 */
@ProductAnnotation(productName = "MySQL")
public class MySQLMetaDialect extends DefaultMetaDialect {

    @Override
    protected String getSchemaInfomationFileName() {
        return "/information/schema/INFORMATION_SCHEMA.mysql.properties";
    }

//    @Override
//    public List<String> getDBCharSet(Connection conn) throws UuDBException {
//
//        String vSQL = "show variables like 'character_set_database'";
//        QueryRunner runner = new QueryRunner();
//        String charset = null;
//
//        try {
//            charset = runner.query(conn, vSQL, new ScalarHandler<String>(2));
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
        return "mysql_57_types.properties";
    }

    @Override
    protected String getJava2JdbcFileName() {
        return "mysql_57_java2jdbc_types.properties";
    }

    @Override
    protected String getJdbc2JavaFileName() {
        return "mysql_57_jdbc2java_types.properties";
    }

    protected String getKeywordsFileName() {
        return "/keywords/mysql_57_keywords.txt";
    }

    protected String getSystemFunctionsFileName() {
        return "/functions/mysql_57_system_functions.xml";
    }

    @Override
    public DatabaseInfo resolveDatabaseInfo() {
        DatabaseInfo databaseInfo = new DatabaseInfo();
        databaseInfo.setProductName("MySQL");
        databaseInfo.setMajorVersion(5);
        databaseInfo.setMinorVersion(7);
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
        return '`';
    }

    public char closeQuote() {
        return '`';
    }

    public String urlWithCharset(String url, String charSet) throws UuDBException {
        if (charSet == null || charSet.isEmpty()) {
            return url;
        }
        if (url.toLowerCase().matches(".*characterencoding=.*")) {
            int begin = url.toLowerCase().indexOf("characterencoding");
            String ssss = url.substring(begin);
            String s = "";
            if (ssss.indexOf("&") != -1) {
                s = ssss.substring(ssss.indexOf("&"));
            }
            return url.substring(0, begin) + "characterEncoding=" + charSet + s;
        } else {
            return url + "?useUnicode=true&characterEncoding=" + charSet;
        }
    }

    public Sequence getSequence(Connection conn, final String sequenceName) throws UuDBException {
        return null;
    }

    public Collection<Sequence> getSequences(Connection conn) throws UuDBException {
        return null;
    }

    @Override
    public String getDefaultCatalog(Connection conn) throws UuDBException {
        try {
            String catalogSQL = "SELECT database()";
            String catalog = new QueryRunner().query(conn, catalogSQL, new ScalarHandler<String>());
            return catalog;
        } catch (SQLException ex) {
            throw new UuDBException(ex, "MetaDialect.getDefaultCatalog Failed.");
        }
    }

//    @Override
//    public void setDefaultCatalog(Connection conn, String name) throws UuDBException {
//        try {
//            String catalogSQL = "USE " + unquote(name);
//            new QueryRunner().update(catalogSQL);
//        } catch (SQLException ex) {
//            throw new UuDBException(ex, "MetaDialect.setDefaultCatalog Failed.");
//        }
//    }
    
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

    public boolean validateDQL(final Connection conn, final String sqlString) throws UuDBException {
    	Statement statement = null;
    	ResultSet s = null;
        try {
            statement = conn.createStatement();
            s = statement.executeQuery("select 1 from (" + sqlString + ") tab where false");
        } catch (SQLException ex) {
            return false;
        } finally {
        	if(statement != null) {
        		try {
					statement.close();
				} catch (SQLException e) {
				}
        	}
        	if(s != null) {
        		try {
					s.close();
				} catch (SQLException e) {
				}
        	}
        }
        return true;
    }

    @Override
    public String getInformationSchemaSQL(String key) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
