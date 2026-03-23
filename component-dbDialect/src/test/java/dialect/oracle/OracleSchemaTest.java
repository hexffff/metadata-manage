package dialect.oracle;

/**
 *
 * @author yd
 * select SYS_CONTEXT('USERENV','CURRENT_SCHEMA') CURRENT_SCHEMA from dual;
 * alter session set current_schema=schema_name
 */
public class OracleSchemaTest {

//    final static String connectionUrl = "jdbc:oracle:thin:@192.168.1.184:1521/orcl";
//    final static String username = "test1";
//    final static String password = "test1";

    public static void main(String[] args) {
//        Connection connection = null;
//        ResultSet rs = null;
//        Statement statement = null;
//        try {
//            connection = DriverManager.getConnection(connectionUrl, username, password);
//            DatabaseMetaData metaData = connection.getMetaData();
//
//            statement = connection.createStatement();
//
//            boolean hasCatalog = metaData.supportsCatalogsInTableDefinitions();
//            boolean hasSchema = metaData.supportsSchemasInTableDefinitions();
//
//            System.out.println("hasCatalog : " + hasCatalog);
//            System.out.println("hasSchema : " + hasSchema);
//
//            if (hasSchema) {
//                rs = statement.executeQuery("SELECT SYS_CONTEXT('USERENV','CURRENT_SCHEMA') CURRENT_SCHEMA FROM DUAL");
//
//                while (rs.next()) {
//                    System.out.println("CURRENT_SCHEMA = " + rs.getString(1));
//                }
//            }
//            rs.close();
//            rs = statement.executeQuery("select count(*) from act_ge_bytearray");
//            int count = 0;
//            while (rs.next()) {
//                count = rs.getInt(1);
//            }
//            System.out.println("\n----count = " + count + "----");
//            rs.close();
//            
//            statement.execute("alter session set current_schema=lbc2");
//            rs = statement.executeQuery("select count(*) from act_ge_bytearray");
//            while (rs.next()) {
//                count = rs.getInt(1);
//            }
//            System.out.println("\n----count = " + count + "----");
//            rs.close();
//        } catch (SQLException ex) {
//            Logger.getLogger(OracleSchemaTest.class.getName()).log(Level.SEVERE, null, ex);
//        }
    }
}
