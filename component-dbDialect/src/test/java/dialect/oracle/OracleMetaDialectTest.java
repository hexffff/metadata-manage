package dialect.oracle;//package com.hxf.lib.db.dialect.oracle;
//
//import com.audaque.lib.db.constants.RetrieveRule;
//import com.hxf.lib.db.dialect.DBServices;
//import com.hxf.lib.db.dialect.MetaDialect;
//import com.audaque.lib.db.metamodel.UuException;
//import com.audaque.lib.db.metamodel.Column;
//import com.audaque.lib.db.metamodel.Schema;
//import com.audaque.lib.db.metamodel.Table;
//import com.audaque.lib.db.metamodel.View;
//import java.util.Collection;
//import java.util.logging.Logger;
//
///**
// *
// * @author yd
// */
//public class OracleMetaDialectTest extends OracleTest {
//
//    private static final Logger logger = Logger.getLogger(OracleMetaDialectTest.class.getName());
//
//    public void testSchemas2() throws UuException{
//        MetaDialect dialect1 = DBServices.instance().lookup(connection, MetaDialect.class);
//        Collection<Schema> schemas = dialect1.getSchemas(connection);
//        for (Schema schema : schemas) {
//            System.out.println(schema.getFullName());
//        }
//    }
//    public void t1estSchemas() throws Exception {
//        MetaDialect dialect1 = DBServices.instance().lookup(connection, MetaDialect.class);
//        Schema schema1 = dialect1.getSchema(connection, "TEST1");
//        Collection<Column> columns1 = dialect1.getColumns(connection, "", "TEST1", "\"V_jt_tab3\"");
//        for (Column column : columns1) {
//            System.out.println(column.getName());
//        }
//        System.out.println("------------------testSchemas-------------------");
//        OracleMetaDialect dialect = new OracleMetaDialect();
//        Schema schema = dialect.getSchema(connection, "TEST1");
//        System.out.println(schema.getName());
//        Schema schema2 = dialect.getSchema(connection, schema.getName());
//        System.out.println(schema2.getName());
//        Collection<View> tables = dialect.getViews(connection, schema);
//        for (View table : tables) {
//            System.out.println(table.getFullName());
//        }
////        Collection<Schema> schemas = dialect.getSchemas(connection);
//        Table table = dialect.getTable(connection, schema.getName(), "ADQM_OBJECT", RetrieveRule.COLUMN | RetrieveRule.PRIMARY_KEY);
//        System.out.println(table.getName() + ", " +table.getPrimaryKey());
//        Collection<Column> columns = dialect.getColumns(connection,table.getName(),RetrieveRule.PRIMARY_KEY);
//        for(Column column : columns){
//            System.out.println(column.getName() + ", " + column.isPartOfPrimaryKey());
//        }
////        for (Schema schema : schemas) {
////            Collection<Table> tables = dialect.getTables(connection, schema);
////            for (Table table : tables) {
////                System.out.println(table.getFullName());
////            }
////        }
//        System.out.println("-----------------testSchemas--------------------");
//    }
//
//    public void Tables() throws Exception {
//        System.out.println("------------------testTables-------------------");
//        OracleMetaDialect dialect = new OracleMetaDialect();
//        Schema schema = dialect.getDefaultSchema(connection);
//        String tableName = "\"ABC\"";
//        Table table = dialect.getTable(connection, schema, tableName);
//        if (table != null) {
//            System.out.println(table.getName());
//        }
//        System.out.println("-----------------testTables--------------------");
//    }
//
//    public void GetColumnsByView() throws Exception {
//        System.out.println("------------------testGetColumnsByView-------------------");
//        OracleMetaDialect dialect = new OracleMetaDialect();
//        Collection<Column> columnsByView = dialect.getColumnsByView(connection, "select * from ABC");
//        for (Column column : columnsByView) {
//            System.out.println(column.getFullName());
//        }
//        System.out.println("-----------------testGetColumnsByView--------------------");
//    }
//
//    public void ValidateSQL() throws Exception {
//        System.out.println("------------------testGetColumnsByView-------------------");
//        OracleMetaDialect dialect = new OracleMetaDialect();
//        boolean result = dialect.validateDQL(connection, "select * from users11111111");
//        System.out.println("result = " + result);
//        System.out.println("-----------------testGetColumnsByView--------------------");
//    }
//}
