package dialect.oracle;

import junit.framework.TestCase;

import java.sql.Connection;
import java.sql.DriverManager;

/**
 *
 * @author yd
 * Oracle8i
 *      jdbc:oracle:thin:@192.168.1.161:1521:ORCL8i         test1/test1
 * Oracle9i
 *      jdbc:oracle:thin:@192.168.1.191:1521:ORCL           test1/test1
 * Oracle10g
 *      jdbc:oracle:thin:@192.168.1.184:1521:ORCL           test1/test1
 * Oracle11g
 *      jdbc:oracle:thin:@192.168.1.191:1521:ORCL           test1/test1
 */
public abstract class OracleTest extends TestCase {

//    final static String connectionUrl = "jdbc:oracle:thin:@192.168.1.184:1521/orcl";
//    final static String connectionUrl = "jdbc:oracle:thin:@192.168.1.161:1521/orcl";
//    final static String connectionUrl = "jdbc:oracle:thin:@192.168.1.181:1521/orcl";
        final static String connectionUrl = "jdbc:oracle:thin:@192.168.1.186:1521/orcl";
    final static String username = "C##test";
    final static String password = getPass();

    private static String getPass(){
    	return "test"; 
    }
    protected static Connection connection;

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        if (connection == null) {
            connection = DriverManager.getConnection(connectionUrl, username, password);
        }
        
    }

    static {
//        PropertyConfigurator.configure(OracleTest.class.getResourceAsStream("/log4j.properties"));
//        Logger loggerConsole = Logger.getRootLogger();
//        loggerConsole.info("HAHAHAHAH");
    }
}
