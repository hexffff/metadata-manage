package dialect.oracle;//package com.hxf.lib.db.dialect.oracle;
//
//import java.io.InputStream;
//import java.io.InputStreamReader;
//import java.sql.PreparedStatement;
//import java.sql.ResultSet;
//import java.sql.SQLException;
//import java.sql.Statement;
//import java.util.logging.Level;
//import java.util.logging.Logger;
//
///**
// *
// * @author yd
// */
//public class CreateClobBlobTest extends OracleTest {
//
//    public void test() {
//
//        PreparedStatement preparedStatement;
//        Statement statement = null;
//        ResultSet rs = null;
//        try {
//            statement = connection.createStatement();
//            try {
//                statement.execute("create table yd_large_object_t(b BLOB,c CLOB)");
//            } catch (Exception e) {
//            }
//
//            preparedStatement = connection.prepareStatement("insert into yd_large_object_t values(?, ?)");
//
//            InputStream inputStream = CreateClobBlobTest.class.getResourceAsStream("215.jpg");
//
//            InputStream inputStream1 = CreateClobBlobTest.class.getResourceAsStream("CreateClobBlobTest.java");
//            InputStreamReader read = new InputStreamReader(inputStream1);
//
//            preparedStatement.setBinaryStream(1, inputStream);
//            preparedStatement.setCharacterStream(2, read);
//            preparedStatement.execute();
//
//            //statement.execute("drop table yd_large_object_t");
//        } catch (SQLException ex) {
//            Logger.getLogger(OracleTypeTest.class.getName()).log(Level.SEVERE, null, ex);
//        }
//    }
//}
