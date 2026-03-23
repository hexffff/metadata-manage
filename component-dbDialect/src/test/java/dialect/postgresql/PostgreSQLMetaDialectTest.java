package dialect.postgresql;

import java.util.logging.Logger;

/**
 *
 * @author yd
 */
public class PostgreSQLMetaDialectTest extends PostgreSQLTest {

    private static final Logger logger = Logger.getLogger(PostgreSQLMetaDialectTest.class.getName());

//     public void test_setAutoCommit(){
//        try {
//            connection.setAutoCommit(true);
//        } catch (SQLException ex) {
//            Logger.getLogger(HiveMetaDialectTest.class.getName()).log(Level.SEVERE, null, ex);
//        }
//     }
    public void testMetaDialect() throws Exception {
//        try {
//            DatabaseMetaData medaData = connection.getMetaData();
//            ResultSet results = medaData.getTypeInfo();
//            while (results.next()) {
//                final String typeName = results.getString("TYPE_NAME");
//                final int jdbcType = results.getInt("DATA_TYPE");
//
//                System.out.println("code=" + jdbcType + " name=" + typeName);
//            }
//            results.close();
//        } catch (SQLException ex) {
////            Logger.getLogger(OracleMetaDialectTest.class.getName()).log(Level.SEVERE, null, ex);
//        }
//        final SchemaOptions schemaCrawlerOptions = new SchemaOptions();
//        SchemaInfoLevel schemaInfoLevel = SchemaInfoLevel.maximum();
//        schemaCrawlerOptions.setSchemaInfoLevel(schemaInfoLevel);
//        schemaCrawlerOptions.setSchemaInclusionRule(new InclusionRule("HR", ""));
//
//        MetaDialect metaDialect = DialectRepository.lookupDialect(connection, MetaDialect.class);
//        metaDialect.setSchemaInfoLevel(schemaInfoLevel);
//        metaDialect.setSchemaOptions(schemaCrawlerOptions);
//        metaDialect.flush(connection);
//
//        logger.debug(metaDialect.getDatabaseInfo().toString());
//        logger.debug(metaDialect.getJdbcDriverInfo().toString());
//        for (Schema schema : metaDialect.getSchemas()) {
//            logger.debug(schema.getName());
//        }
//
//        StringBuilder sb = new StringBuilder("Show Tables\n");
//        for (Table table : metaDialect.getTables()) {
//            sb.append("\nCREATE TABLE ").append(table.getFullName());
//            sb.append(" (\n");
//            for (Column column : table.getColumns()) {
//                sb.append("\t").append(column.getName()).append(" ");
//                sb.append(column.getType().getName());
//                sb.append(column.getWidth());
//                sb.append('\n');
//            }
//            sb.append(");\n");
//        }
//        logger.debug(sb.toString());
    }
}
