package dialect.oracle;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Administrator
 * 本测试用例用以说明：
 * 表达式组成的列只有类型，是数据库内部临时的列，
 * 因此外部不可能取除数据类型之外的列的属性！
 * 从而否定了select语句取列的需求！
 * --而只能取select投影操作的每列的数据类型
 */
public class OracleExpressionTypeTest extends OracleTest {

    public void test() {
        Statement statement = null;
        ResultSet rs = null;
        try {
            statement = connection.createStatement();
            try {
                statement.execute("create table yd_varchar_t(col varchar(8))");
            } catch (Exception e) {
            }

            statement.execute("insert into yd_varchar_t values('')");
            statement.execute("insert into yd_varchar_t values('1')");
            statement.execute("insert into yd_varchar_t values('11')");
            statement.execute("insert into yd_varchar_t values('111')");
            statement.execute("insert into yd_varchar_t values('1111')");
            rs = statement.executeQuery("select (t.col || '9876543210') as col from yd_varchar_t t");
            ResultSetMetaData rsMetaData = rs.getMetaData();
            System.out.println("datatype : " + rsMetaData.getColumnType(1));
            statement.execute("drop table yd_varchar_t");
        } catch (SQLException ex) {
            Logger.getLogger(OracleExpressionTypeTest.class.getName()).log(Level.SEVERE, null, ex);
        }finally {
            try {
                rs.close();
            } catch (SQLException e) {
            }
        }
    }
}
