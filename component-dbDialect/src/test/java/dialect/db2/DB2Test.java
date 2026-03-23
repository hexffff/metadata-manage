package dialect.db2;

import junit.framework.TestCase;

import java.sql.Connection;
import java.sql.DriverManager;

/**
 *
 * @author yd
 */
public abstract class DB2Test extends TestCase {

    final static String connectionUrl = "jdbc:db2://192.168.1.181:50000/test";
    final static String username = "db2inst1";
    final static String password = getPass();

    private static String getPass(){
    	return "db2inst1"; 
    }
    protected static Connection connection;

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        if (connection == null) {
            try {
                Class.forName("com.ibm.db2.jcc.DB2Driver");
            } catch (ClassNotFoundException ex) {
            }
            try {
                connection = DriverManager.getConnection(connectionUrl, username, password);
            } catch (Exception e) {
                System.out.println(e.getMessage());
                throw e;
            }
        }
    }
}
