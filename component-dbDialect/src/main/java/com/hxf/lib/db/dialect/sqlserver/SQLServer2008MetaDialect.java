package com.hxf.lib.db.dialect.sqlserver;

import com.hxf.lib.db.dialect.ProductAnnotation;
import com.hxf.lib.db.metamodel.DatabaseInfo;

/**
 *
 * @author platform
 */
@ProductAnnotation(productName = "Microsoft SQL Server", majorVersion = 2008, minorVersion = 2)
public class SQLServer2008MetaDialect extends SQLServerMetaDialect {

    @Override
    protected String getSchemaInfomationFileName() {
        return "/information/schema/INFORMATION_SCHEMA.sqlserver_2008r2.properties";
    }

    @Override
    protected String getJdbcTypeFileName() {
        return "sqlserver_2008r2_types.properties";
    }

    @Override
    protected String getJava2JdbcFileName() {
        return "sqlserver_2008r2_java2jdbc_types.properties";
    }

    @Override
    protected String getJdbc2JavaFileName() {
        return "sqlserver_2008r2_jdbc2java_types.properties";
    }

    @Override
    public DatabaseInfo resolveDatabaseInfo() {
        DatabaseInfo databaseInfo = new DatabaseInfo();
        databaseInfo.setProductName("Microsoft SQL Server");
        databaseInfo.setMajorVersion(2008);
        databaseInfo.setMinorVersion(2);
        return databaseInfo;
    }
}
