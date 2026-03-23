package dialect.oracle;//package com.hxf.lib.db.dialect.oracle;
//
//import java.lang.reflect.Constructor;
//import java.lang.reflect.Field;
//import java.lang.reflect.InvocationTargetException;
//import java.lang.reflect.Method;
//import java.sql.PreparedStatement;
//import java.sql.ResultSet;
//import java.sql.SQLException;
//import java.sql.Statement;
//import java.util.logging.Level;
//import java.util.logging.Logger;
//import oracle.jdbc.driver.DBConversion;
//
///**
// *
// * @author Administrator
// */
//public class OracleValidateSQL extends OracleTest {
//
//    public void test() {
//        Statement statement = null;
//        ResultSet rs = null;
//        String sql = "select Col1,col23 from yd_date_type_t";
//        try {
//            statement = connection.createStatement();
//            try {
//                statement.execute("create table yd_date_type_t(col1 date,col2 timestamp)");
//            } catch (Exception e) {
//            }
//
//            PreparedStatement preparedStatement = connection.prepareStatement(sql);
//
//            DBConversion conversion = null;
//            oracle.jdbc.driver.OracleConnection t4CConnection = (oracle.jdbc.driver.OracleConnection) connection;
//            Field[] fileds = t4CConnection.getClass().getFields();
//            for (Field field : fileds) {
//                if (field.getName().equals("conversion")) {
//                    field.setAccessible(true);
//                    conversion = (DBConversion) field.get(t4CConnection);
//                    break;
//                }
//            }
//            Constructor constructor = null;
//            Constructor[] constructors = Class.forName("oracle.jdbc.driver.OracleSql").getDeclaredConstructors();
//            for (Constructor constructor1 : constructors) {
//                constructor1.setAccessible(true);
//                constructor = constructor1;
//                break;
//            }
//            oracle.jdbc.driver.OracleSql oracleSql = (oracle.jdbc.driver.OracleSql) constructor.newInstance(conversion);
//            Method initialize = oracleSql.getClass().getDeclaredMethod("initialize", String.class);
//            initialize.setAccessible(true);
//            Method parse = oracleSql.getClass().getDeclaredMethod("parse", String.class);
//            parse.setAccessible(true);
//
//            initialize.invoke(oracleSql, new Object[]{sql});
//            String newSQL = (String) parse.invoke(oracleSql, new Object[]{sql});
//            System.out.println(newSQL);
//            statement.execute("drop table yd_date_type_t");
//
//        } catch (NoSuchMethodException ex) {
//            Logger.getLogger(OracleValidateSQL.class.getName()).log(Level.SEVERE, null, ex);
//        } catch (ClassNotFoundException ex) {
//            Logger.getLogger(OracleValidateSQL.class.getName()).log(Level.SEVERE, null, ex);
//        } catch (InstantiationException ex) {
//            Logger.getLogger(OracleValidateSQL.class.getName()).log(Level.SEVERE, null, ex);
//        } catch (IllegalAccessException ex) {
//            Logger.getLogger(OracleValidateSQL.class.getName()).log(Level.SEVERE, null, ex);
//        } catch (IllegalArgumentException ex) {
//            Logger.getLogger(OracleValidateSQL.class.getName()).log(Level.SEVERE, null, ex);
//        } catch (InvocationTargetException ex) {
//            Logger.getLogger(OracleValidateSQL.class.getName()).log(Level.SEVERE, null, ex);
//        } catch (SecurityException ex) {
//            Logger.getLogger(OracleValidateSQL.class.getName()).log(Level.SEVERE, null, ex);
//        } catch (SQLException ex) {
//            Logger.getLogger(OracleTypeTest.class.getName()).log(Level.SEVERE, null, ex);
//        }
//    }
//}
