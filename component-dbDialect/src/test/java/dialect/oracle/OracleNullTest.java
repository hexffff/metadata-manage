package dialect.oracle;

import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Administrator
 */
public class OracleNullTest extends OracleTest {

    public void test() {
        Statement statement = null;
        ResultSet rs = null;
        try {
            statement = connection.createStatement();
            try {
                statement.execute("create table yd_null_t(id integer,col1 integer,col2 varchar2(22))");
            } catch (Exception e) {
            }

            statement.execute("insert into yd_null_t values(1,null,null)");
            statement.execute("insert into yd_null_t values(2,null,'')");
            statement.execute("insert into yd_null_t values(3,'',null)");
            statement.execute("insert into yd_null_t values(4,'','')");
            
            PreparedStatement preparedStatement = connection.prepareStatement("insert into yd_null_t values(?,?,?)");
           
            preparedStatement.setInt(1, 5);
            preparedStatement.setNull(2, Types.VARCHAR);
            preparedStatement.setNull(3, Types.VARCHAR);
            preparedStatement.addBatch();
            preparedStatement.setInt(1, 6);
            ParameterMetaData pmd = preparedStatement.getParameterMetaData();
            preparedStatement.setNull(2, pmd.getParameterType(2));
            preparedStatement.setNull(3, pmd.getParameterType(3));
            preparedStatement.addBatch();
            preparedStatement.executeBatch();
            connection.commit();
            rs = statement.executeQuery("select * from yd_null_t t where t.col1 is null and t.col2 is null");
            while (rs.next()) {
                System.out.print(rs.getInt(1) + ", ");
                System.out.print(rs.getInt(2) + ", ");
                System.out.print(rs.getString(3));
                System.out.println("");
            }
            statement.execute("drop table yd_null_t");
        } catch (SQLException ex) {
            Logger.getLogger(OracleNullTest.class.getName()).log(Level.SEVERE, null, ex);
        }finally {
            try {
                rs.close();
            } catch (SQLException e) {
            }
        }
    }
}
