package com.hxf.lib.db.dialect.sqlserver;

import com.hxf.lib.db.dialect.ProductAnnotation;
import com.hxf.lib.db.metamodel.DatabaseInfo;

/**
 *
 * @author platform
 */
@ProductAnnotation(productName = "Microsoft SQL Server", majorVersion = 2000)
public class SQLServer2000MetaDialect extends SQLServerMetaDialect {

    @Override
    protected String getSchemaInfomationFileName() {
        return "/information/schema/INFORMATION_SCHEMA.sqlserver_2000.properties";
    }

    @Override
    protected String getJdbcTypeFileName() {
        return "sqlserver_2000_types.properties";
    }

    @Override
    protected String getJava2JdbcFileName() {
        return "sqlserver_2000_java2jdbc_types.properties";
    }

    @Override
    protected String getJdbc2JavaFileName() {
        return "sqlserver_2000_jdbc2java_types.properties";
    }

    @Override
    public DatabaseInfo resolveDatabaseInfo() {
        DatabaseInfo databaseInfo = new DatabaseInfo();
        databaseInfo.setProductName("Microsoft SQL Server");
        databaseInfo.setMajorVersion(2000);
        databaseInfo.setMinorVersion(0);
        return databaseInfo;
    }
}
