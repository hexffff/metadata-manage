package dialect.oracle;//package com.hxf.lib.db.dialect.oracle;
//
//import com.audaque.lib.core.exception.AdqException;
//import com.hxf.lib.db.dialect.DialectRepository;
//import com.hxf.lib.db.dialect.MetaDialect;
//import com.audaque.lib.db.metamodel.Column;
//import com.audaque.lib.db.metamodel.Schema;
//import com.audaque.lib.db.metamodel.Table;
//import java.sql.DatabaseMetaData;
//import java.sql.Date;
//import java.sql.ResultSet;
//import java.sql.ResultSetMetaData;
//import java.sql.SQLException;
//import java.sql.Statement;
//import java.util.Collection;
//import java.util.logging.Level;
//import java.util.logging.Logger;
//
///**
// *
// * @author Administrator
// */
//public class OracleTypeTest extends OracleTest {
//
//    public void test() {
//        
//        Statement statement = null;
//        ResultSet rs = null;
//        try {
//            statement = connection.createStatement();
//            try {
//                statement.execute("create table yd_date_type_t(col1 date,col2 timestamp,bd BINARY_DOUBLE)");
//            } catch (Exception e) {
//            }
//
//            statement.execute("insert into yd_date_type_t values(to_timestamp('1999-12-01 11:00:00.123456','YYYY-MM-DD HH:MI:SS.FF6'),current_timestamp,1234567890.0987654321)");
//            statement.execute("insert into yd_date_type_t values(current_date,current_timestamp,1234567890.0987654321)");
//            statement.execute("insert into yd_date_type_t values(sysdate,current_timestamp,1234567890.0987654321)");
//            rs = statement.executeQuery("select * from yd_date_type_t");
//            ResultSetMetaData rsMetaData = rs.getMetaData();
//            System.out.println("date-type : " + rsMetaData.getColumnType(1));
//            System.out.println("timestamp-type : " + rsMetaData.getColumnType(2));
//            System.out.println("BINARY_DOUBLE-type : " + rsMetaData.getColumnType(3));
//            while (rs.next()) {
//                System.out.print(rs.getObject(1).getClass().getName() + ", ");
//                System.out.print(rs.getObject(2).getClass().getName() + ", ");
//                System.out.print(rs.getObject(3).getClass().getName() + ", ");
//                System.out.print(rs.getTimestamp(1).getClass().getName() + ", ");
//                System.out.print(rs.getTimestamp(2).getClass().getName());
//            }
//            rs.close();
//            connection.commit();
//            statement.execute("drop table yd_date_type_t");
//
//            System.out.println("------------------!!-------------------");
//            try {
//                statement.execute("create table yd_date_t(col1 date,col2 timestamp)");
//                
//            } catch (Exception e) {
//                System.out.println("!!create table yd_date_t(col1 date,col2 timestamp)");
//            }
//
//            statement.execute("insert into yd_date_t values(sysdate,sysdate)");
//            connection.commit();
//
//            DatabaseMetaData dmd = connection.getMetaData();
//            rs = dmd.getColumns(null, null, "yd_date_t".toUpperCase(), "%");
//            ResultSetMetaData rm = rs.getMetaData();
//            int noofcols = rm.getColumnCount();
//
////            if (rs.next()) {
////                for (int i = 0; i < noofcols; i++) {
////                    System.out.println(rm.getColumnName(i + 1) + ": \t\t" + rs.getString(i + 1));
////                }
////            }
//            while (rs.next()) {
//                int dataType = rs.getInt("DATA_TYPE");
//                System.out.println("dataType = " + dataType);
//            }
//
//
//            System.out.println("-----------------!!--------------------");
//
//            MetaDialect metaDialect = DialectRepository.lookupDialect(connection, MetaDialect.class);
//            Schema schema = metaDialect.getSchema(connection, "test1");
//            Collection<Column> columns = metaDialect.getColumns(connection, new Table(schema, "yd_date_t".toUpperCase()));
//            for (Column column : columns) {
//                System.out.println(column.getName() + "," + column.getType().getName());
//            }
//            statement.execute("drop table yd_date_t");
//        } catch (AdqException ex) {
//            Logger.getLogger(OracleTypeTest.class.getName()).log(Level.SEVERE, null, ex);
//        } catch (SQLException ex) {
//            Logger.getLogger(OracleTypeTest.class.getName()).log(Level.SEVERE, null, ex);
//        }
//
//        oracle.sql.DATE date = new oracle.sql.DATE();
//
//        Date date1 = new Date(System.currentTimeMillis());
//        byte[] bytes = oracle.sql.DATE.toBytes(date1);
//        Date date2 = oracle.sql.DATE.toDate(bytes);
//        System.out.println(((java.util.Date) date1).toString());
//        System.out.println(((java.util.Date) date2).toString());
//
//
//
//    }
//}
