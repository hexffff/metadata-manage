package dialect.hive;

import junit.framework.TestCase;

import java.sql.Connection;
import java.sql.DriverManager;

/**
 *
 * @author yd
 */
public abstract class HiveTest extends TestCase {

//    final static String connectionUrl = "jdbc:hive://172.16.1.214:10000/default";
//    final static String username = "test";
//    final static String password = "test";
    final static String connectionUrl = "jdbc:hive://172.16.1.10:10000/default";
    final static String username = "test";
    final static String password = getPass();

    private static String getPass(){
    	return "test"; 
    }
    protected static Connection connection;

    static {
        try {
            Class.forName("org.apache.hadoop.hive.jdbc.HiveDriver");
        } catch (ClassNotFoundException ex) {
        }
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        if (connection == null) {
            try {
                connection = DriverManager.getConnection(connectionUrl, username, password);
            } catch (Exception e) {
                System.out.println(e.getMessage());
                throw e;
            }
        }
    }
}
