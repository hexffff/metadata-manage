package dialect.mysql;

/**
 *
 * @author yd
 * mysql catalog 就是schema
 */
public class MySQLSchemaTest {

//    final static String connectionUrl = "jdbc:mysql://192.168.1.184:3306/dsdev1";
//    final static String username = "dsdev1";
//    final static String password = "dsdev1";
    final static String connectionUrl = "jdbc:mysql://localhost:3306/hive?createDatabaseIfNotExist=true";
    final static String username = "root";
    final static String password = "";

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
//            rs = statement.executeQuery("SELECT database()");
//
//            while (rs.next()) {
//                System.out.println("database = " + rs.getString(1));
//            }
//            rs.close();
//
//
//            System.out.println("getCatalog = " + connection.getCatalog());
//
//            MetaDialect metaDialect = DBServices.instance().lookup(connection, MetaDialect.class);
//            Collection<Schema> schemas = metaDialect.getSchemas(connection);
//
//            for (Schema schema : schemas) {
//                System.out.println(schema.getFullName());
//            }
//
//            Schema dsdev1 = metaDialect.getSchema(connection, "mysql");
//            Collection<Table> tables = metaDialect.getTables(connection, dsdev1);
//            for (Table table : tables) {
//                System.out.println(table.getFullName());
//            }
//            System.out.println("-------------------------------------");
//            Schema test = metaDialect.getSchema(connection, "test");
//            tables = metaDialect.getTables(connection, test);
//            for (Table table : tables) {
//                System.out.println(table.getFullName());
//            }
//            
//            statement.execute("USE test");
//            
//            rs = statement.executeQuery("SELECT database()");
//
//            while (rs.next()) {
//                System.out.println("database = " + rs.getString(1));
//            }
//            rs.close();
//            
//            rs = statement.executeQuery("select count(*) from test.v");
//            int count = 0;
//            while (rs.next()) {
//                count = rs.getInt(1);
//            }
//            System.out.println("\n----count = " + count + "----");
//            rs.close();
//        } catch (AdqException ex) {
//            Logger.getLogger(MySQLSchemaTest.class.getName()).log(Level.SEVERE, null, ex);
//        } catch (SQLException ex) {
//            Logger.getLogger(MySQLSchemaTest.class.getName()).log(Level.SEVERE, null, ex);
//        }
    }
}
