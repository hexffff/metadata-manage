package dialect.mysql;

import com.hxf.lib.core.exception.UuException;
import junit.framework.TestCase;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author yd
 */
public abstract class MySQLTest extends TestCase {

    final static String connectionUrl = "jdbc:mysql://192.168.1.184:3306/dsdev1";
    final static String username = "dsdev1";
    final static String password = getPass();

    private static String getPass(){
    	return "dsdev1"; 
    }
    protected static Connection connection;

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        if (connection == null) {
            connection = DriverManager.getConnection(connectionUrl, username, password);
        }
    }

    public static void main(String[] args) throws UuException {
        try {
            connection = DriverManager.getConnection(connectionUrl, username, password);
        } catch (SQLException ex) {
            Logger.getLogger(MySQLTest.class.getName()).log(Level.SEVERE, null, ex);
        }
//        MySQLMetaDialect dialect = new MySQLMetaDialect();
//        try {
//            Collection<Schema> schemas = dialect.getSchemas(connection);
//            for (Schema schema : schemas) {
//                System.out.println("schema:" + schema.getName());
//            }
//        } catch (AdqException ex) {
//            Logger.getLogger(MySQLTest.class.getName()).log(Level.SEVERE, null, ex);
//        }
    }
}
