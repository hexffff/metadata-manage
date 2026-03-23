package dialect.sybase;

import junit.framework.TestCase;

import java.sql.Connection;

/**
 *
 * @author yd
 */
public abstract class SybaseTest extends TestCase {

//    final static String connectionUrl = "jdbc:sybase:Tds:192.168.1.184:5000/test";
//    final static String username = "test1";
//    final static String password = "test123";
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
