package dialect.oracle;//package com.hxf.lib.db.dialect.oracle;
//
//import java.io.PrintWriter;
//import java.math.BigDecimal;
//import java.sql.DriverManager;
//import java.sql.PreparedStatement;
//import java.sql.ResultSet;
//import java.sql.SQLException;
//import java.sql.Statement;
//import java.util.logging.Level;
//import java.util.logging.Logger;
//
///**
// * 注意，这里必须是nvarchar，否则存不进去
////CREATE OR REPLACE TYPE YD_STRUCTTYPE AS OBJECT(s nvarchar2(30), i NUMBER);
////CREATE OR REPLACE TYPE YD_NUMBERARRAY AS VARRAY(10) OF NUMBER(12, 2)
////
////CREATE TABLE yd_struct_t(i NUMBER, obj yd_StructType);
////CREATE TABLE yd_array_t(array yd_NumberArray);
////
////select * from yd_struct_t;
////select * from yd_array_t;
////
////drop table yd_struct_t;
////drop type YD_STRUCTTYPE;
// */
//public class Oracle_Struct_ArrayTest extends OracleTest {
//
//    public void test() {
//        Statement statement = null;
//        ResultSet rs = null;
//        try {
//            DriverManager.setLogWriter(new PrintWriter(System.out));
//            connection = DriverManager.getConnection(connectionUrl, username, password);
//            statement = connection.createStatement();
//
//            //插入STRUCT数据
//            Object[] values = new Object[]{"string", new BigDecimal(123)};
//            oracle.sql.StructDescriptor structDesc = oracle.sql.StructDescriptor.createDescriptor("YD_STRUCTTYPE", connection);
//            java.sql.Struct struct = new oracle.sql.STRUCT(structDesc, connection, values);
//            // Create a prepared statement for insertion into test
//            PreparedStatement ps = connection.prepareStatement("INSERT INTO yd_struct_t VALUES(?,?)");
//            // Set the values to insert
//            ps.setInt(1, 1);
//            ps.setObject(2, struct);
//            // Insert the new row
//            ps.execute();
//            ps.close();
//            System.out.println(structDesc.descType());
//
//            System.out.println("-------------");
//            Object[] attributes = struct.getAttributes();
//            for (Object object : attributes) {
//                System.out.println(object);
//            }
//            System.out.println("-------------");
//
//            //插入VARRAY数据
//            // Create an oracle.sql.ARRAY object to hold the values
//            oracle.sql.ArrayDescriptor arrayDesc = oracle.sql.ArrayDescriptor.createDescriptor("YD_NUMBERARRAY", connection);
//            int arrayValues[] = {123, 234};
//            java.sql.Array array = new oracle.sql.ARRAY(arrayDesc, connection, arrayValues);
//            // Create a prepared statement for insertion into varray_table
//            ps = connection.prepareStatement("INSERT INTO yd_array_t VALUES(?)");
//            // Set the values to insert
//            ps.setArray(1, array);
//            // Insert the new row
//            ps.execute();
//
//            System.out.println("------!!-------");
//            String baseTypeName = array.getBaseTypeName();
//            System.out.println(baseTypeName);
//            System.out.println("-------------");
//
//            //读取STRUCT数据
//            rs = statement.executeQuery("SELECT * FROM yd_struct_t");
//            while (rs.next()) {
//                // Get the Struct_Test value from the second column obj
//                struct = (java.sql.Struct) rs.getObject(2);
//                // Get the object1 values from each row
//                values = struct.getAttributes();
//                // Get the first value of object1, which is a string
//                String str = (String) values[0];
//                BigDecimal i = (BigDecimal) values[1];
//                System.out.println(rs.getBigDecimal(1).toString() + " : " + str + ", " + i.toString());
//            }
//
//            rs.close();
//            //读取VARRAY数据
//            // Select rows from varray_table
//            rs = statement.executeQuery("SELECT * FROM yd_array_t");
//            // Get the VARRAY values from each row
//            while (rs.next()) {
//                // Get the VARRAY value in the first column
//                array = rs.getArray(1);
//                // Get the VARRAY elements; values.length is the number of values in the VARRAY
//                java.math.BigDecimal[] vs = (java.math.BigDecimal[]) array.getArray();
//
//                for (java.math.BigDecimal v : vs) {
//                    System.out.println(v.toString());
//                }
//            }
//
//        } catch (SQLException ex) {
//            Logger.getLogger(Oracle_Struct_ArrayTest.class.getName()).log(Level.SEVERE, null, ex);
//        } finally {
//            try {
//                rs.close();
//                statement.close();
//                connection.close();
//            } catch (SQLException ex) {
//                Logger.getLogger(Oracle_Struct_ArrayTest.class.getName()).log(Level.SEVERE, null, ex);
//            }
//        }
//    }
//}
