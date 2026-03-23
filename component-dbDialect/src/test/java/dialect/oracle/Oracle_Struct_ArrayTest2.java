package dialect.oracle;

import java.io.PrintWriter;
import java.math.BigDecimal;
import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 注意，这里必须是nvarchar，否则存不进去
//CREATE OR REPLACE TYPE YD_STRUCTTYPE AS OBJECT(s nvarchar2(30), i NUMBER);
//CREATE OR REPLACE TYPE YD_NUMBERARRAY AS VARRAY(10) OF NUMBER(12, 2)
//
//CREATE TABLE yd_struct_t(i NUMBER, obj yd_StructType);
//CREATE TABLE yd_array_t(array yd_NumberArray);
//
//select * from yd_struct_t;
//select * from yd_array_t;
//
//drop table yd_struct_t;
//drop type YD_STRUCTTYPE;
 */
public class Oracle_Struct_ArrayTest2 extends OracleTest {

    public void test() {
        Statement statement = null;
        ResultSet rs = null;
        try {
            DriverManager.setLogWriter(new PrintWriter(System.out));
            connection = DriverManager.getConnection(connectionUrl, username, password);
            statement = connection.createStatement();

            //插入STRUCT数据
            Object[] values = new Object[]{"string", new BigDecimal(123)};
            java.sql.Struct struct = connection.createStruct("YD_STRUCTTYPE", values);
            PreparedStatement ps = connection.prepareStatement("INSERT INTO yd_struct_t VALUES(?,?)");
            
            ps.setInt(1, 1);
            ps.setObject(2, struct);
            // Insert the new row
            ps.execute();
            ps.close();
            
            //插入VARRAY数据
            java.sql.Array array;
            Object[] arrayValues = new BigDecimal[]{BigDecimal.valueOf(123), BigDecimal.valueOf(234)};
//            /*
//             * class T4CConnection extends PhysicalConnection
//             * 没有实现这个借口，纠结吧...
//             */
//            java.sql.Array array = connection.createArrayOf("YD_NUMBERARRAY", arrayValues);
//            // Create a prepared statement for insertion into varray_table
//            ps = connection.prepareStatement("INSERT INTO yd_array_t VALUES(?)");
//            // Set the values to insert
//            ps.setArray(1, array);
//            // Insert the new row
//            ps.execute();

            //读取STRUCT数据
            rs = statement.executeQuery("SELECT * FROM yd_struct_t");
            while (rs.next()) {
                // Get the Struct_Test value from the second column obj
                struct = (java.sql.Struct) rs.getObject(2);
                // Get the object1 values from each row
                values = struct.getAttributes();
                // Get the first value of object1, which is a string
                String str = (String) values[0];
                BigDecimal i = (BigDecimal) values[1];
                System.out.println(rs.getBigDecimal(1).toString() + " : " + str + ", " + i.toString());
            }

            rs.close();
            //读取VARRAY数据
            // Select rows from varray_table
            rs = statement.executeQuery("SELECT * FROM yd_array_t");
            // Get the VARRAY values from each row
            while (rs.next()) {
                // Get the VARRAY value in the first column
                array = rs.getArray(1);
                // Get the VARRAY elements; values.length is the number of values in the VARRAY
                BigDecimal[] vs = (BigDecimal[]) array.getArray();

                for (BigDecimal v : vs) {
                    System.out.println(v.toString());
                }
            }

        } catch (SQLException ex) {
            Logger.getLogger(Oracle_Struct_ArrayTest2.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (statement != null) {
                    statement.close();
                }
                connection.close();
            } catch (SQLException ex) {
                Logger.getLogger(Oracle_Struct_ArrayTest2.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }
}
