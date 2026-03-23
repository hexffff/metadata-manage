package com.hxf.lib.db.dialect.sqlserver;

import com.hxf.lib.db.dialect.ProductAnnotation;
import com.hxf.lib.db.metamodel.DatabaseInfo;

/**
 *
 * @author platform
 */
@ProductAnnotation(productName = "Microsoft SQL Server", majorVersion = 2005)
public class SQLServer2005MetaDialect extends SQLServerMetaDialect {
    
    @Override
    protected String getSchemaInfomationFileName() {
        return "/information/schema/INFORMATION_SCHEMA.sqlserver_2005.properties";
    }

    @Override
    protected String getJdbcTypeFileName() {
        return "sqlserver_2005_types.properties";
    }

    @Override
    protected String getJava2JdbcFileName() {
        return "sqlserver_2005_java2jdbc_types.properties";
    }

    @Override
    protected String getJdbc2JavaFileName() {
        return "sqlserver_2005_jdbc2java_types.properties";
    }

    @Override
    public DatabaseInfo resolveDatabaseInfo() {
        DatabaseInfo databaseInfo = new DatabaseInfo();
        databaseInfo.setProductName("Microsoft SQL Server");
        databaseInfo.setMajorVersion(2005);
        databaseInfo.setMinorVersion(0);
        return databaseInfo;
    }
}
