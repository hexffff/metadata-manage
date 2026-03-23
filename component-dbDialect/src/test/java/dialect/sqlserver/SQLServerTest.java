package dialect.sqlserver;

import junit.framework.TestCase;

import java.sql.Connection;

/**
 *
 * @author yd
 */
public abstract class SQLServerTest extends TestCase {

//    final static String connectionUrl = "jdbc:sqlserver://192.168.1.163:1434;databaseName=demo";
//    final static String username = "sa";
//    final static String password = "111111";
//    final static String connectionUrl = "jdbc:sqlserver://192.168.1.161:1433;databaseName=testsql2005";
//    final static String username = "test1";
//    final static String password = "test1";
//    final static String connectionUrl = "jdbc:sqlserver://192.168.1.164:1433;databaseName=test";
//    final static String username = "sa";
//    final static String password = "111111";
    protected static Connection connection;

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        if (connection == null) {
            try {
//                connection = DriverManager.getConnection(connectionUrl, username, password);
            } catch (Exception e) {
                System.out.println(e.getMessage());
                throw e;
            }
        }
    }
}
