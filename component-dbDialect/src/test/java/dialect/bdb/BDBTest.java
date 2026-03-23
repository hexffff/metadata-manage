package dialect.bdb;

import junit.framework.TestCase;

import java.sql.Connection;
import java.sql.DriverManager;

/**
 *
 * @author yd
 */
public abstract class BDBTest extends TestCase {

    final static String connectionUrl = "jdbc:sqlite:/d:/BerkelyDB.bdb";
    final static String username = "test";
    final static String password = getPass();
    private static String getPass(){
    	return ""; 
    }
    protected static Connection connection;

    static {
        try {
            Class.forName("SQLite.JDBCDriver");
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
