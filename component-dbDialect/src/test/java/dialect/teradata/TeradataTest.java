package dialect.teradata;

import junit.framework.TestCase;

import java.sql.Connection;

/**
 *
 * @author yd
 */
public abstract class TeradataTest extends TestCase {

//    final static String connectionUrl = "jdbc:teradata://192.168.1.80/aaa";
//    final static String username = "aaa";
//    final static String password = "aaa";
    protected static Connection connection;

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        if (connection == null) {
//            connection = DriverManager.getConnection(connectionUrl, username, password);
        }
    }

    static {
//        PropertyConfigurator.configure(OracleTest.class.getResourceAsStream("/log4j.properties"));
//        Logger loggerConsole = Logger.getRootLogger();
//        loggerConsole.info("HAHAHAHAH");
    }
}
