package com.hxf.lib.db.dialect.gbase;

import com.hxf.lib.db.dialect.ProductAnnotation;
import com.hxf.lib.db.dialect.def.DefaultMetaDialect;
import com.hxf.lib.db.metamodel.DatabaseInfo;

/**
 * 
 * <p>
 * Title: GBaseMetaDialect
 * </p>
 * 
 * <p>
 * Description:
 * </p>
 * 
 * @author hxf
 * 
 * @date 2019年6月20日
 * 
 */
@ProductAnnotation(productName = "GBase")
public class GBaseMetaDialect extends DefaultMetaDialect {


	@Override
	protected String getSchemaInfomationFileName() {
		return "/information/schema/INFORMATION_SCHEMA.gbase_86.properties";
	}

	@Override
	protected String getJdbcTypeFileName() {
		return "gbase_86_types.properties";
	}

	@Override
	protected String getJava2JdbcFileName() {
		return "gbase_86_java2jdbc_types.properties";
	}

	@Override
	protected String getJdbc2JavaFileName() {
		return "gbase_86_jdbc2java_types.properties";
	}

	@Override
	protected String getKeywordsFileName() {
		return "/keywords/gbase_86_keywords.txt";
	}

	@Override
	protected String getSystemFunctionsFileName() {
		return "/functions/gbase_86_system_functions.xml";
	}

	@Override
	protected DatabaseInfo resolveDatabaseInfo() {
		DatabaseInfo databaseInfo = new DatabaseInfo();
		databaseInfo.setProductName("GBase");
		databaseInfo.setMajorVersion(8);
		databaseInfo.setMinorVersion(6);
		return databaseInfo;
	}

	@Override
	public boolean supportSequence() {
		return true;
	}

	@Override
	public boolean supportSynonym() {
		return true;
	}
	
	public char openQuote() {
        return '`';
    }

    public char closeQuote() {
        return '`';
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

//	@Override
//	public Collection<String> getDBCharSet(Connection conn) throws UuDBException {
//		  String vSQL = "show variables like 'character_set_database'";
//	        QueryRunner runner = new QueryRunner();
//	        String charset = null;
//
//	        try {
//	            charset = runner.query(conn, vSQL, new ScalarHandler<String>(2));
//	        } catch (SQLException ex) {
//	            throw new UuDBException(ex, "Error : MetaDialect.getDBCharSet");
//	        }
//	        if (charset != null) {
//	            return Collections.singletonList(charset);
//	        }
//	        return Collections.EMPTY_LIST;
//	}

}
