package com.hxf.lib.db.dialect.db2;

import com.hxf.lib.db.dialect.ProductAnnotation;
import com.hxf.lib.db.metamodel.DatabaseInfo;

/**
 *
 * @author yd
 */
@ProductAnnotation(productName = "DB2", majorVersion = 390)
public class DB2390MetaDialect extends DB2MetaDialect {

    @Override
    protected String getSchemaInfomationFileName() {
        return "/information/schema/INFORMATION_SCHEMA.db2_390.properties";
    }

//    @Override
//    public List<String> getDBCharSet(Connection conn) throws UuDBException {
//        return Collections.EMPTY_LIST;
//    }

    @Override
    protected String getJdbcTypeFileName() {
        return "db2_390_types.properties";
    }

    @Override
    protected String getJava2JdbcFileName() {
        return "db2_390_java2jdbc_types.properties";
    }

    @Override
    protected String getJdbc2JavaFileName() {
        return "db2_390_jdbc2java_types.properties";
    }

    @Override
    public DatabaseInfo resolveDatabaseInfo() {
        DatabaseInfo dbInfo = new DatabaseInfo();
        dbInfo.setProductName("BDB");
        dbInfo.setMajorVersion(390);
        dbInfo.setMinorVersion(0);
        return dbInfo;
    }
}
