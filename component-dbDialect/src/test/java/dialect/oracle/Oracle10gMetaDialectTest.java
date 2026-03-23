package dialect.oracle;

import com.hxf.lib.core.exception.UuException;

import java.sql.SQLException;

/**
 *
 * @author yd
 */
public class Oracle10gMetaDialectTest {

//    final static String connectionUrl = "jdbc:oracle:thin:@192.168.1.184:1521/orcl";
//    final static String username = "test1";
//    final static String password = "test1";
//    protected static Connection connection;
//    protected static MetaDialect metaDialect;

//    static {
//        Connection conn = null;
//        try {
//            Class.forName("oracle.jdbc.OracleDriver");
//            conn = DriverManager.getConnection(connectionUrl, username, password);
//            metaDialect = DBServices.instance().lookup(conn, MetaDialect.class);
//        } catch (ClassNotFoundException ex) {
//            Logger.getLogger(Oracle10gMetaDialectTest.class.getName()).log(Level.SEVERE, null, ex);
//        } catch (UuException ex) {
//            Logger.getLogger(Oracle10gMetaDialectTest.class.getName()).log(Level.SEVERE, null, ex);
//        } catch (SQLException ex) {
//            Logger.getLogger(Oracle10gMetaDialectTest.class.getName()).log(Level.SEVERE, null, ex);
//        }
//        connection = conn;
//    }

    public static void main(String[] args) throws SQLException, UuException {
//        if (connection == null) {
//            System.out.println("can't connect to "
//                    + "\n\turl=[" + connectionUrl + "]"
//                    + "\n\tusername=[" + username + "]"
//                    + "\n\tpassword=[" + password + "]");
//            return;
//        }
//        if (metaDialect == null) {
//            DatabaseInfo databaseInfo = DBServices.getDatabaseInfo(connection);
//            System.out.println("Can't find MetaData by "
//                    + "\n\tproductName=[" + databaseInfo.getProductName() + "]"
//                    + "\n\tmajorVersion=[" + databaseInfo.getMajorVersion() + "]"
//                    + "\n\tminorVersion=[" + databaseInfo.getMinorVersion() + "]");
//            return;
//        }
//
//        QueryRunner queryRunner = new QueryRunner();
//
//        //获取数据库版本信息
//        System.out.println("-----------------------------");
//        String versionSql = "select * from v$version";
//        List<Object[]> versionInfos = queryRunner.query(connection, versionSql, new ArrayListHandler());
//        System.out.println("Oracle version informations:");
//        for (Object[] object : versionInfos) {
//            System.out.println("\t" + object[0]);
//        }
//        System.out.println("-----------------------------");
//
//        {
//            System.out.println("\n<<<<<<<<<<<<<<<getDatabaseInfo<<<<<<<<<<<<<<<");
//
//            DatabaseInfo databaseInfo = metaDialect.getDatabaseInfo();
//            System.out.println(databaseInfo);
//
//            System.out.println(metaDialect.getDatabaseInfo(connection));
//            System.out.println("\n>>>>>>>>>>>>>>>getDatabaseInfo>>>>>>>>>>>>>>>");
//        }
//
//        {
//            System.out.println("\n<<<<<<<<<<<<<<<getJdbcDriverInfo<<<<<<<<<<<<<<<");
//
//            JdbcDriverInfo jdbcDriverInfo = metaDialect.getJdbcDriverInfo(connection);
//            System.out.println(jdbcDriverInfo);
//
//            System.out.println("\n>>>>>>>>>>>>>>>getJdbcDriverInfo>>>>>>>>>>>>>>>");
//        }
//
//        {
//            System.out.println("\n<<<<<<<<<<<<<<<base info<<<<<<<<<<<<<<<");
//
//            System.out.println("supportCatalog = " + metaDialect.supportCatalog());
//            System.out.println("supportSchema = " + metaDialect.supportSchema());
//            System.out.println("supportTriger = " + metaDialect.supportTriger());
//            System.out.println("supportSynonym = " + metaDialect.supportSynonym());
//            System.out.println("supportSequence = " + metaDialect.supportSequence());
//            System.out.println("openQuote = " + metaDialect.openQuote());
//            System.out.println("closeQuote = " + metaDialect.closeQuote());
//            System.out.println("getDefaultCatalog = " + metaDialect.getDefaultCatalog(connection));
//            System.out.println("getDefaultSchema = " + metaDialect.getDefaultSchema(connection).getFullName());
//            System.out.println("getDefaultSchema = " + metaDialect.getDefaultSchemaName(connection));
//            System.out.println("getUserName = " + metaDialect.getUserName(connection));
//
//            System.out.println("\n>>>>>>>>>>>>>>>base info>>>>>>>>>>>>>>>");
//        }
//
//        {
//            System.out.println("\n<<<<<<<<<<<<<<<jdbc types<<<<<<<<<<<<<<<");
//
//            Collection<ColumnDataType> columnDataTypes = metaDialect.getColumnDataTypes();
//            for (ColumnDataType columnDataType : columnDataTypes) {
//                System.out.println("name = " + columnDataType.getName() + ", jdbcType = " + columnDataType.getJdbcType());
//                System.out.print("\tJavaTypes : ");
//                int[] javaTypes = metaDialect.getCandidateJavaTypes(columnDataType.getJdbcType());
//                for (int javaType : javaTypes) {
//                    System.out.print(metaDialect.getJavaTypeName(javaType));
//                    System.out.print(" ");
//                }
//                System.out.println("");
//            }
//            System.out.println("\n>>>>>>>>>>>>>>>jdbc types>>>>>>>>>>>>>>>");
//
//            System.out.println("\n>>>>>>>>>>>>>>>java types>>>>>>>>>>>>>>>");
//            for (int javaType = JavaType.BOOLEAN; javaType <= JavaType.OBJECT; javaType++) {
//                int[] jdbcTypes = metaDialect.getCandidateJdbcTypes(javaType);
//                System.out.println("name = " + metaDialect.getJavaTypeName(javaType) + ", javaType = " + javaType);
//                System.out.print("\tJdbcTypes : ");
//                for (int jdbcType : jdbcTypes) {
//                    System.out.print(metaDialect.getJdbcTypeName(jdbcType));
//                    System.out.print(" ");
//                }
//                System.out.println("");
//            }
//
//            System.out.println("\n>>>>>>>>>>>>>>>java types>>>>>>>>>>>>>>>");
//        }
//
//        {
//            System.out.println("\n<<<<<<<<<<<<<<<getKeyWords<<<<<<<<<<<<<<<");
//
//            Collection<String> keyWords = metaDialect.getKeyWords();
//            final int rowNum = 8;
//            int i = 0;
//            for (String string : keyWords) {
//                System.out.print(String.format("%-12s", string));
//                if (++i == rowNum) {
//                    i = 0;
//                    System.out.println("");
//                }
//            }
//
//            System.out.println("\n\ntotal key words = " + keyWords.size());
//
//            System.out.println("\n>>>>>>>>>>>>>>>getKeyWords>>>>>>>>>>>>>>>");
//        }
//
//        {
//            System.out.println("\n<<<<<<<<<<<<<<<getSystemFunctions<<<<<<<<<<<<<<<");
//
//            Collection<SystemFunction> systemFunctions = metaDialect.getSystemFunctions();
//            for (SystemFunction systemFunction : systemFunctions) {
//                System.out.println("name = " + systemFunction.getName());
//                System.out.println("syntax = " + systemFunction.getSyntax());
//                List<Arg> as = systemFunction.getArgs();
//                for (Arg arg : as) {
//                    System.out.println(Arrays.asList(arg.getJdbcTypes()));
//                }
//                List<String> examples = systemFunction.getExamples();
//                for (String example : examples) {
//                    System.out.println(example);
//                }
//                System.out.println("description = " + systemFunction.getDescription());
//            }
//
//            System.out.println("\n\ntotal functions = " + systemFunctions.size());
//
//            System.out.println("\n>>>>>>>>>>>>>>>getSystemFunctions>>>>>>>>>>>>>>>");
//        }
//
//        {
//            System.out.println("\n<<<<<<<<<<<<<<<getDatabase<<<<<<<<<<<<<<<");
//
////            Database database = metaDialect.getDatabase(connection, RetrieveRule.VIEW | RetrieveRule.QUOTED);
////            for (Table table : database.getTables()) {
////                System.out.println(table.getFullName());
////            }
//
//            System.out.println("\n>>>>>>>>>>>>>>>getDatabase>>>>>>>>>>>>>>>");
//        }
//
//        {
//            System.out.println("\n<<<<<<<<<<<<<<<getCatalogs<<<<<<<<<<<<<<<");
//
//            Collection<String> catalogs = metaDialect.getCatalogs(connection);
//            for (String catalog : catalogs) {
//                System.out.println(catalog);
//            }
//
//            System.out.println("\n>>>>>>>>>>>>>>>getCatalogs>>>>>>>>>>>>>>>");
//        }
//
//        {
//            System.out.println("\n<<<<<<<<<<<<<<<getSchemas<<<<<<<<<<<<<<<");
//
//            Collection<Schema> schemas = metaDialect.getSchemas(connection, RetrieveRule.QUOTED);
//            for (Schema schema : schemas) {
//                System.out.println(schema.getFullName());
//            }
//
//            System.out.println("\n>>>>>>>>>>>>>>>getSchemas>>>>>>>>>>>>>>>");
//        }
//
//        {
//            long t1 = System.currentTimeMillis();
//            System.out.println("\n<<<<<<<<<<<<<<<getTables<<<<<<<<<<<<<<<");
//
////            Collection<Table> tables = metaDialect.getTables(connection, (String) null, null, "OPB_\\w*BUS\\w*", RetrieveRule.REGEX | RetrieveRule.QUOTED);
//            Collection<Table> tables = metaDialect.getTables(connection, (String) null, "TEST1", null, RetrieveRule.QUOTED);
//            long t2 = System.currentTimeMillis();
//            System.out.println("total time : " + (t2 - t1));
//            for (Table table : tables) {
//                System.out.println(table.getFullName());
//            }
//
//            System.out.println("\n>>>>>>>>>>>>>>>getTables>>>>>>>>>>>>>>>");
//        }
//
//        {
//            System.out.println("\n<<<<<<<<<<<<<<<getViews<<<<<<<<<<<<<<<");
//
//            Collection<View> views = metaDialect.getViews(connection, (String) null, "TEST1", "", RetrieveRule.QUOTED);
//            for (View view : views) {
//                System.out.println(view.getFullName());
//            }
//
//            System.out.println("\n>>>>>>>>>>>>>>>getViews>>>>>>>>>>>>>>>");
//        }
//
//        {
//            System.out.println("\n<<<<<<<<<<<<<<<getTableIndices<<<<<<<<<<<<<<<");
//
//            Collection<Index> indices = metaDialect.getTableIndices(connection, (String) null, "test1", "ADQM_DFLOW_SOURCE_RUNTIME", RetrieveRule.QUOTED);
//            for (Index index : indices) {
//                System.out.println(index.getFullName());
//            }
//
//            System.out.println("\n>>>>>>>>>>>>>>>getTableIndices>>>>>>>>>>>>>>>");
//        }
//
//        {
//            System.out.println("\n<<<<<<<<<<<<<<<getIndices<<<<<<<<<<<<<<<");
//
////            Collection<Index> indices = metaDialect.getIndices(connection, (String) null, "test1","ADQIDX_DFLOW_SOURCE_RUNTIME1", RetrieveRule.QUOTED);
////            for (Index index : indices) {
////                System.out.println(index.getFullName());
////            }
//
//            System.out.println("\n>>>>>>>>>>>>>>>getIndices>>>>>>>>>>>>>>>");
//        }
//
//
//        {
//            System.out.println("\n<<<<<<<<<<<<<<<getSequences<<<<<<<<<<<<<<<");
//
//            Collection<Sequence> sequences = metaDialect.getSequences(connection, (String) null, "TEST1", null, RetrieveRule.QUOTED);
//            for (Sequence sequence : sequences) {
//                System.out.println(sequence.getFullName());
//            }
//
//            for (int i = 0; i < 10; i++) {
//                System.out.print(metaDialect.nextValue(connection, "SEQUENCE1") + ", ");
//                System.out.println(metaDialect.currValue(connection, "SEQUENCE1"));
//            }
//
//            System.out.println("\n>>>>>>>>>>>>>>>getSequences>>>>>>>>>>>>>>>");
//        }
//
//        {
//            System.out.println("\n<<<<<<<<<<<<<<<getProcedures<<<<<<<<<<<<<<<");
//
//            Collection<Procedure> procedures = metaDialect.getProcedures(connection, (String) null, "TEST1", "A%", RetrieveRule.QUOTED);
//            for (Procedure procedure : procedures) {
//                System.out.println(procedure.getFullName());
//            }
//
//            System.out.println("\n>>>>>>>>>>>>>>>getProcedures>>>>>>>>>>>>>>>");
//        }
//
//        {
//            System.out.println("\n<<<<<<<<<<<<<<<getFunctions<<<<<<<<<<<<<<<");
//
//            Collection<Function> functions = metaDialect.getFunctions(connection, (String) null, "TEST1", "GETMAXID%", RetrieveRule.QUOTED);
//            for (Function function : functions) {
//                System.out.println(function.getFullName());
//            }
//
//            System.out.println("\n>>>>>>>>>>>>>>>getFunctions>>>>>>>>>>>>>>>");
//        }
//
//        {
//            System.out.println("\n<<<<<<<<<<<<<<<getColumns<<<<<<<<<<<<<<<");
//
//            Collection<Column> columns = metaDialect.getColumns(connection,  "ACT_GE_BYTEARRAY");
//            for (Column column : columns) {
//                System.out.println(column.getFullName());
//            }
//
//            System.out.println("\n>>>>>>>>>>>>>>>getColumns>>>>>>>>>>>>>>>");
//        }
//
//        {
//            System.out.println("\n<<<<<<<<<<<<<<<getProcedurePatameters<<<<<<<<<<<<<<<");
//            Procedure procedure = metaDialect.getProcedure(connection, "a_test_1");
//            Collection<ProcedureColumn> procedureColumns = metaDialect.getProcedurePatameters(connection, procedure);
//            for (ProcedureColumn procedureColumn : procedureColumns) {
//                System.out.println(procedureColumn.getFullName());
//            }
//
//            System.out.println("\n>>>>>>>>>>>>>>>getProcedurePatameters>>>>>>>>>>>>>>>");
//        }
//
//        {
//            System.out.println("\n<<<<<<<<<<<<<<<getFunctionPatameters<<<<<<<<<<<<<<<");
//            Function function = metaDialect.getFunction(connection, "getMaxId");
//            Collection<FunctionColumn> functionColumns = metaDialect.getFunctionPatameters(connection, function);
//            for (FunctionColumn functionColumn : functionColumns) {
//                System.out.println(functionColumn.getFullName());
//            }
//
//            System.out.println("\n>>>>>>>>>>>>>>>getFunctionPatameters>>>>>>>>>>>>>>>");
//        }
//
//        {
//            System.out.println("\n<<<<<<<<<<<<<<<getPrimaryKey<<<<<<<<<<<<<<<");
//
//            Table table = metaDialect.getTable(connection, "ACT_GE_BYTEARRAY");
//            PrimaryKey primaryKey = metaDialect.getPrimaryKey(connection, table, RetrieveRule.QUOTED);
//            System.out.println(primaryKey.getFullName());
//
//            System.out.println("\n>>>>>>>>>>>>>>>getPrimaryKey>>>>>>>>>>>>>>>");
//        }
//
//        {
//            System.out.println("\n<<<<<<<<<<<<<<<getForeignKeys<<<<<<<<<<<<<<<");
//
//            Table table = metaDialect.getTable(connection, "ACT_GE_BYTEARRAY");
//            Collection<ForeignKey> foreignKeys = metaDialect.getForeignKeys(connection, table, RetrieveRule.QUOTED);
//            for (ForeignKey foreignKey : foreignKeys) {
//                System.out.println(foreignKey.getFullName());
//            }
//            System.out.println("=== foreignKeys = importedKeys union exportedKeys ===");
//            System.out.println("importedKeys : ");
//            Collection<ForeignKey> importedKeys = metaDialect.getImportedKeys(connection, table, RetrieveRule.QUOTED);
//            for (ForeignKey foreignKey : importedKeys) {
//                System.out.println(foreignKey.getFullName());
//            }
//            System.out.println("exportedKeys : ");
//            Collection<ForeignKey> exportedKeys = metaDialect.getExportedKeys(connection, table, RetrieveRule.QUOTED);
//            for (ForeignKey foreignKey : exportedKeys) {
//                System.out.println(foreignKey.getFullName());
//            }
//
//            System.out.println("\n>>>>>>>>>>>>>>>getForeignKeys>>>>>>>>>>>>>>>");
//        }
    }
}
