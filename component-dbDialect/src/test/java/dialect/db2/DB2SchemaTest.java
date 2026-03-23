package dialect.db2;

/**
 *
 * @author yd mysql catalog 就是schema
 */
public class DB2SchemaTest {

    final static String connectionUrl = "jdbc:db2://192.168.1.181:50000/test";
    final static String username = "db2inst1";
    final static String password = getPass();

    private static String getPass(){
    	return "db2inst1"; 
    }
    static {
        try {
            Class.forName("com.ibm.db2.jcc.DB2Driver");
        } catch (ClassNotFoundException ex) {
        }
    }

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
//            System.out.println("getCatalog = " + connection.getCatalog());
//
//            MetaDialect metaDialect = DBServices.instance().lookup(connection, MetaDialect.class);
//            Collection<Schema> schemas = metaDialect.getSchemas(connection);
//
//            for (Schema schema : schemas) {
//                System.out.println(schema.getFullName());
//            }
//            System.out.println("----------------tables---------------------");
//            Schema dsdev1 = metaDialect.getSchema(connection, "db2inst1");
//            Collection<Table> tables = metaDialect.getTables(connection, dsdev1);
//            for (Table table : tables) {
//                System.out.println(table.getFullName());
//            }
//            System.out.println("------------------default schema-------------------");
//            Schema defaultSchema = metaDialect.getDefaultSchema(connection);
//        } catch (UuException ex) {
//            Logger.getLogger(MySQLSchemaTest.class.getName()).log(Level.SEVERE, null, ex);
//        } catch (SQLException ex) {
//            Logger.getLogger(MySQLSchemaTest.class.getName()).log(Level.SEVERE, null, ex);
//        }finally{
//        		try {
//        			if(statement!=null){
//        				statement.close();
//        			}
//        			if(rs!=null){
//        				rs.close();
//        			}
//        			if(connection!=null){
//        				connection.close();
//        			}
//				} catch (SQLException e) {
//					LOGGER.error(e);
//				}
//        	
//        }
    }
}
