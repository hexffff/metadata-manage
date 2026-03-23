package dialect.postgresql;

import junit.framework.TestCase;

import java.sql.Connection;
import java.sql.DriverManager;

/**
 *
 * @author yd
 */
public abstract class PostgreSQLTest extends TestCase {

//    final static String connectionUrl = "jdbc:postgresql://192.168.1.184:5432/test";
//    final static String username = "test1";
//    final static String password = "test1";
    final static String connectionUrl = "jdbc:postgresql://172.16.1.91:6432/tpch";
    final static String username = "gpadmin";
    final static String password = getPass();

    private static String getPass(){
    	return "gpadmin"; 
    }
    protected static Connection connection;

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        if (connection == null) {
            connection = DriverManager.getConnection(connectionUrl, username, password);
        }
    }
}
