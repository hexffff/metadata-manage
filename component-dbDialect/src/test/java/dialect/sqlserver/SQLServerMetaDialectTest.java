package dialect.sqlserver;//package com.hxf.lib.db.dialect.sqlserver;
//
//import com.audaque.lib.core.exception.AdqException;
//import com.hxf.lib.db.dialect.DialectRepository;
//import com.hxf.lib.db.dialect.MetaDialect;
//import com.audaque.lib.db.metamodel.Database;
//import com.audaque.lib.db.metamodel.NamedObjectList;
//import com.audaque.lib.db.metamodel.Schema;
//import com.audaque.lib.db.metamodel.Table;
//import java.util.Collection;
//import java.util.logging.Level;
//import java.util.logging.Logger;
//
///**
// *
// * @author yd
// */
//public class SQLServerMetaDialectTest extends SQLServerTest {
//
//    public void testSchemas() throws Exception {
//        System.out.println("------------------testSchemas-------------------");
//        MetaDialect dialect = DialectRepository.lookupDialect(connection, MetaDialect.class);
//        Collection<Schema> schemas = dialect.getSchemas(connection);
////        for (Schema schema : schemas) {
////            System.out.println("------" + schema.getName() + "------" );
////            Collection<Table> tables = dialect.getTables(connection, schema);
////            for (Table table : tables) {
////                System.out.println(table.getFullName());
////            }
////        }
//
//        Schema schema = dialect.getSchema(connection, "\"lijia\".\"dbo\"");
//        System.out.println(schema.getName());
//        Schema schema1 = dialect.getSchema(connection, schema.getName());
//        System.out.println(schema1.getName());
//        System.out.println("-----------------testSchemas--------------------");
//    }
//}
