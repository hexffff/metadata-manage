package dialect.sqlite;

import junit.framework.TestCase;

import java.sql.Connection;
import java.sql.DriverManager;

/**
 *
 * @author yd
 */
public abstract class SQLiteTest extends TestCase {

    final static String dbFile = "d:/test.db";
    final static String connectionUrl = "jdbc:sqlite://" + dbFile;
    /*
     * 内存模式
     */
    final static String connectionMemoryUrl = "jdbc:sqlite::memory:";
    final static String username = "";
    final static String password = "";
    protected static Connection connection;

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        if (connection == null) {
            connection = DriverManager.getConnection(connectionUrl);
        }
    }
}
