package dialect.sqlserver;

/**
 *
 * @author yd
 * select SYS_CONTEXT('USERENV','CURRENT_SCHEMA') CURRENT_SCHEMA from dual;
 * alter session set current_schema=schema_name
 */
public class SQLServerSchemaTest {

//    final static String connectionUrl = "jdbc:sqlserver://192.168.1.164:1433;databaseName=test";
//    final static String username = "sa";
//    final static String password = "111111";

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
//                rs = statement.executeQuery("SELECT DB_NAME(),DB_ID(),USER_NAME(),SCHEMA_NAME()");
//
//                while (rs.next()) {
//                    System.out.println("DB_NAME = " + rs.getString(1));
//                    System.out.println("DB_ID = " + rs.getString(2));
//                    System.out.println("USER_NAME = " + rs.getString(3));
//                    System.out.println("SCHEMA_NAME = " + rs.getString(4));
//                }
//            }
//            rs.close();
//            
//            System.out.println("getCatalog = " + connection.getCatalog());
//            
////            rs = statement.executeQuery("select count(*) from act_ge_bytearray");
////            int count = 0;
////            while (rs.next()) {
////                count = rs.getInt(1);
////            }
////            System.out.println("\n----count = " + count + "----");
////            rs.close();
////            
////            statement.execute("alter session set current_schema=lbc2");
////            rs = statement.executeQuery("select count(*) from act_ge_bytearray");
////            while (rs.next()) {
////                count = rs.getInt(1);
////            }
////            System.out.println("\n----count = " + count + "----");
////            rs.close();
//        } catch (SQLException ex) {
//            Logger.getLogger(SQLServerSchemaTest.class.getName()).log(Level.SEVERE, null, ex);
//        }
    }
}
