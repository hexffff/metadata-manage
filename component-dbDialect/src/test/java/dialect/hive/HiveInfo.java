package dialect.hive;

import java.sql.*;

/*
 */
public class HiveInfo extends HiveTest {

    public void test() {
        Statement statement = null;
        ResultSet rs = null;
        CallableStatement call = null;
        try {
            System.out.println("xxxxxxxxxxxxxxx DatabaseMetaData xxxxxxxxxxxxxxxx");
            DatabaseMetaData metaData = connection.getMetaData();
            System.out.println(connection.isReadOnly());
            System.out.println(connection.getAutoCommit());
            System.out.println("isReadOnly? : " + metaData.isReadOnly());
            System.out.println("URL : " + metaData.getURL());
            System.out.println("UserName : " + metaData.getUserName());
            System.out.println("DriverName : " + metaData.getDriverName());
            System.out.println("DriverVersion : " + metaData.getDriverVersion());
            System.out.println("MajorVersion : " + metaData.getDriverMajorVersion());
            System.out.println("DriverMinorVersion : " + metaData.getDriverMinorVersion());
            System.out.println("DatabaseProductName : " + metaData.getDatabaseProductName());
            System.out.println("DatabaseProductVersion : " + metaData.getDatabaseProductVersion());
            System.out.println("DatabaseMajorVersion : " + metaData.getDatabaseMajorVersion());
            System.out.println("DatabaseMinorVersion : " + metaData.getDatabaseMinorVersion());
            System.out.println("supportsANSI92EntryLevelSQL? : " + metaData.supportsANSI92EntryLevelSQL());
            System.out.println("supportsANSI92IntermediateSQL? : " + metaData.supportsANSI92IntermediateSQL());
            System.out.println("supportsANSI92FullSQL? : " + metaData.supportsANSI92FullSQL());
            System.out.println("supportsCoreSQLGrammar? : " + metaData.supportsCoreSQLGrammar());
            System.out.println("supportsAlterTableWithAddColumn? : " + metaData.supportsAlterTableWithAddColumn());
            System.out.println("supportsSchemasInProcedureCalls? : " + metaData.supportsSchemasInProcedureCalls());
            System.out.println("supportsSchemasInTableDefinitions? : " + metaData.supportsSchemasInTableDefinitions());
            System.out.println("supportsCatalogsInTableDefinitions? : " + metaData.supportsCatalogsInTableDefinitions());


            System.out.println("Keywords : \n" + metaData.getSQLKeywords());
            System.out.println("NumericFunctions : \n" + metaData.getNumericFunctions());
            System.out.println("StringFunctions : \n" + metaData.getStringFunctions());
            System.out.println("SystemFunctions : \n" + metaData.getSystemFunctions());
            System.out.println("TimeDateFunctions : \n" + metaData.getTimeDateFunctions());
            System.out.println("SearchStringEscape : " + metaData.getSearchStringEscape());
            System.out.println("ExtraNameCharacters : " + metaData.getExtraNameCharacters());
            System.out.println("CatalogTerm : " + metaData.getCatalogTerm());
            System.out.println("SchemaTerm : " + metaData.getSchemaTerm());

            System.out.println("\nxxxxxxxxxxxxxx catalog schema xxxxxxxxxxxxxxxxx");
            System.out.println(connection.getCatalog());
            rs = connection.getMetaData().getSchemas();
            while (rs.next()) {
                System.out.print(rs.getString("TABLE_SCHEM"));
            }
            rs.close();
            System.out.println("\nxxxxxxxxxxxxxx drop Table xxxxxxxxxxxxxxxxx");
            statement = connection.createStatement();
            statement.setMaxRows(4);
            try {
                statement.executeUpdate("drop table T_TEST");
            } catch (Exception e) {
            } finally {
            }

            System.out.println("xxxxxxxxxxxxxx craete Table  xxxxxxxxxxxxxxxxx");
            statement.executeQuery("create table T_TEST("
                    + "a INT, "
                    + "b STRING, "
                    + "c ARRAY<STRING>, "
                    + "d MAP<STRING,ARRAY<STRING>>"
                    + ") "
                    + "ROW FORMAT DELIMITED "
                    + "FIELDS TERMINATED BY ';' "
                    + "COLLECTION ITEMS TERMINATED BY ',' "
                    + "MAP KEYS TERMINATED BY ':' "
                    + "STORED AS TEXTFILE");
            System.out.println("xxxxxxxxxxxxxx insert Table  xxxxxxxxxxxxxxxxx");
            statement.executeQuery("LOAD DATA LOCAL INPATH '/home/test/yedong/T_SQL_TEST.TXT' OVERWRITE INTO TABLE T_TEST");
            System.out.println("xxxxxxxxxxxxxx select Table  xxxxxxxxxxxxxxxxx");
            rs = statement.executeQuery("select * from T_TEST");
            while (rs.next()) {
                System.out.print(rs.getString(1) + ", ");
                System.out.print(rs.getString(2) + ", ");
                System.out.print(rs.getString(3) + ", ");
                System.out.println(rs.getString(4));
            }
            rs.close();

            System.out.println("xxxxxxxxxxxxxx getTables xxxxxxxxxxxxxxxxx");
            /*
             * TABLE,VIEW,SYSTEM TABLE,GLOBAL TEMPORARY, ALIAS,SYNONYM
             */
            rs = metaData.getTables(null, "TEST1", "T_TEST", new String[]{"TABLE"});
            System.out.println("TABLE_CAT   TABLE_SCHEM   TABLE_NAME    TABLE_TYPE     REMARKS");
            while (rs.next()) {
                System.out.print(rs.getString("TABLE_CAT") + ", ");
                System.out.print(rs.getString("TABLE_SCHEM") + ", ");
                System.out.print(rs.getString("TABLE_NAME") + ", ");
                System.out.print(rs.getString("TABLE_TYPE") + ", ");
                System.out.println(rs.getString("REMARKS"));
            }
            rs.close();

            System.out.println("xxxxxxxxxxxxxx getColumns xxxxxxxxxxxxxxxxx");
            rs = metaData.getColumns(null, "TEST1", "T_TEST", null);
            while (rs.next()) {
                System.out.print(rs.getString("TABLE_CAT") + ", ");
                System.out.print(rs.getString("TABLE_SCHEM") + ", ");
                System.out.print(rs.getString("TABLE_NAME") + ", ");
                System.out.print(rs.getString("COLUMN_NAME") + ", ");
                System.out.print(rs.getShort("DATA_TYPE") + ", ");
                System.out.print(rs.getString("TYPE_NAME") + ", ");
                System.out.print(rs.getInt("COLUMN_SIZE") + ", ");
                System.out.print(rs.getInt("BUFFER_LENGTH") + ", ");
                System.out.print(rs.getInt("NUM_PREC_RADIX") + ", ");
                System.out.print(rs.getInt("NULLABLE") + ", ");
                System.out.print(rs.getString("COLUMN_DEF") + ", ");
                System.out.print(rs.getInt("SQL_DATA_TYPE") + ", ");
                System.out.print(rs.getInt("SQL_DATETIME_SUB") + ", ");
                System.out.print(rs.getInt("CHAR_OCTET_LENGTH") + ", ");
                System.out.print(rs.getInt("ORDINAL_POSITION") + ", ");
                System.out.print(rs.getString("IS_NULLABLE") + ", ");
                System.out.println(rs.getString("REMARKS"));
            }
            rs.close();

            System.out.println("xxxxxxxxxxxxx getCatalogs xxxxxxxxxxxxxxxxxx");
            rs = metaData.getCatalogs();
            while (rs.next()) {
                System.out.println(rs.getString(1));
            }

            System.out.println("xxxxxxxxxxxxx getSchemas xxxxxxxxxxxxxxxxxx");
            rs = metaData.getSchemas();
            while (rs.next()) {
                System.out.println(rs.getString(1));
            }

            System.out.println("@xxxxxxxxxxxxxxx getUDTs xxxxxxxxxxxxxxxx@");
            rs = metaData.getUDTs(null, "TEST1", "%", null);
            while (rs.next()) {
                System.out.print(rs.getString("TYPE_CAT") + ", ");
                System.out.print(rs.getString("TYPE_SCHEM") + ", ");
                System.out.print(rs.getString("TYPE_NAME") + ", ");
                System.out.print(rs.getString("CLASS_NAME") + ", ");
                System.out.print(rs.getString("DATA_TYPE") + ", ");
                //               System.out.print(rs.getShort("BASE_TYPE") + ", ");
                System.out.println(rs.getString("REMARKS"));
            }
        } catch (SQLException e) {
            System.out.println("");
            SQLException ex = e;
            while (ex != null) {
                System.out.println("SQL State : " + ex.getSQLState());
                System.out.println("Error Code : " + ex.getErrorCode());
                System.out.println("Message : " + ex.getMessage());
                ex = ex.getNextException();
            }
        } finally {
            try {
                if (call != null) {
                    call.close();
                }
                if (rs != null) {
                    rs.close();
                }
                if (statement != null) {
                    statement.close();
                }

                if (connection != null) {
                    SQLWarning warning = connection.getWarnings();
                    int i = 1;
                    while (warning != null) {
                        System.out.println(String.format(
                                "%4d,%6s,%6d,%s",
                                i, warning.getSQLState(), warning.getErrorCode(), warning.getMessage()));
                        warning = warning.getNextWarning();
                    }
                    connection.close();
                }
            } catch (SQLException e) {
            }
        }
    }
}
