package com.hxf.lib.db.dialect.hive;

import com.hxf.lib.db.dialect.ProductAnnotation;
import com.hxf.lib.db.dialect.def.DefaultMetaDialect;
import com.hxf.lib.db.metamodel.DatabaseInfo;
import com.hxf.lib.db.metamodel.UuDBException;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 *
 * @author yd
 */
@ProductAnnotation(productName = "Hive")
public class HiveMetaDialect extends DefaultMetaDialect {

    @Override
    protected String getSchemaInfomationFileName() {
        return "/information/schema/INFORMATION_SCHEMA.hive_11.properties";
    }

//    @Override
//    public List<String> getDBCharSet(Connection conn) throws UuDBException {
//        return Collections.singletonList("UTF-8");
//    }

    @Override
    protected String getJdbcTypeFileName() {
        return "hive_11_types.properties";
    }

    @Override
    protected String getJava2JdbcFileName() {
        return "hive_11_java2jdbc_types.properties";
    }

    @Override
    protected String getJdbc2JavaFileName() {
        return "hive_11_jdbc2java_types.properties";
    }

    protected String getKeywordsFileName() {
        return "/keywords/hive_11_keywords.txt";
    }

    protected String getSystemFunctionsFileName() {
        return "/functions/hive_11_system_functions.xml";
    }

    @Override
    public DatabaseInfo resolveDatabaseInfo() {
        DatabaseInfo databaseInfo = new DatabaseInfo();
        databaseInfo.setProductName("Hive");
        databaseInfo.setMajorVersion(11);
        databaseInfo.setMinorVersion(0);
        return databaseInfo;
    }

    @Override
    public boolean supportSequence() {
        return false;
    }

    @Override
    public boolean supportSynonym() {
        return false;
    }

    @Override
    public boolean supportTriger() {
        return false;
    }

    @Override
    public boolean supportCatalog() {
        return false;
    }

    @Override
    public boolean supportSchema() {
        return true;
    }

    @Override
    public boolean validateDQL(final Connection conn, final String sqlString) throws UuDBException {
    	Statement statement = null;
    	ResultSet s = null;
        try {
            statement = conn.createStatement();
            try {
                statement.setQueryTimeout(10);
            } catch (SQLException ex) {
            }
            s = statement.executeQuery("explain " + sqlString);
        } catch (SQLException ex) {
            return false;
        } finally {
        	if(statement != null) {
        		try {
					statement.close();
				} catch (SQLException e) {
				}
        	}
        	if(s !=  null) {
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
