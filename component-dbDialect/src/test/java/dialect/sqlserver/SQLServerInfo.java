package dialect.sqlserver;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SQLServerInfo extends SQLServerTest {

//    public static void testTypeInfo() {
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
//            Logger.getLogger(SQLServerInfo.class.getName()).log(Level.SEVERE, null, ex);
//        }
//    }
    public void testIS_AUTOINCREMENT() {
        try {
            DatabaseMetaData metaData = connection.getMetaData();
            ResultSet results = metaData.getColumns("ReportServer", "INFORMATION_SCHEMA", "CHECK_CONSTRAINTS", null);

            final ResultSetMetaData rsMetaData = results.getMetaData();
            final List<String> resultSetColumns = new ArrayList<String>();
            for (int i = 0; i < rsMetaData.getColumnCount(); i++) {
                String columnName;
                columnName = rsMetaData.getColumnLabel(i + 1);
                if (isBlank(columnName)) {
                    columnName = rsMetaData.getColumnName(i + 1);
                }
                resultSetColumns.add(columnName.toUpperCase());
            }
            String value = null;
            while (results.next()) {
                for (int i = 0; i < resultSetColumns.size(); i++) {
                    String name = resultSetColumns.get(i);
                    if (name.equals("IS_AUTOINCREMENT")) {
                        System.out.println("!!");
                        value = results.getString(name);
                    }
                    System.out.println(name + ", " + results.getObject(name));
                }
                System.out.println("\n**********************************\n");
            }
        } catch (SQLException ex) {
            Logger.getLogger(SQLServerInfo.class.getName()).log(Level.SEVERE, null, ex);
        }

    }

    public static boolean isBlank(final String text) {
        final int textLength;
        if (text == null || (textLength = text.length()) == 0) {
            return true;
        }
        for (int i = 0; i < textLength; i++) {
            if (!Character.isWhitespace(text.charAt(i))) {
                return false;
            }
        }
        return true;
    }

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

            System.out.println("Keywords : \n" + metaData.getSQLKeywords());
            System.out.println("NumericFunctions : \n" + metaData.getNumericFunctions());
            System.out.println("StringFunctions : \n" + metaData.getStringFunctions());
            System.out.println("SystemFunctions : \n" + metaData.getSystemFunctions());
            System.out.println("TimeDateFunctions : \n" + metaData.getTimeDateFunctions());
            System.out.println("SearchStringEscape : " + metaData.getSearchStringEscape());
            System.out.println("ExtraNameCharacters : " + metaData.getExtraNameCharacters());
            System.out.println("CatalogTerm : " + metaData.getCatalogTerm());
            System.out.println("SchemaTerm : " + metaData.getSchemaTerm());

            System.out.println("xxxxxxxxxxxxxx executeQuery xxxxxxxxxxxxxxxxx");
            statement = connection.createStatement();
            statement.setMaxFieldSize(32);
            statement.setMaxRows(4);
            statement.setQueryTimeout(10);
            try {
                statement.executeUpdate("drop table T_TEST");
            } catch (Exception e) {
            } finally {
            }
            statement.executeUpdate("create table T_TEST (id nvarchar(64), name VARCHAR(64))");
            statement.executeUpdate("insert into T_TEST values('2012-10-10', '2013')");
            statement.executeUpdate("insert into T_TEST values('2012-10-10', '2014')");
            rs = statement.executeQuery("select * from T_TEST");
            while (rs.next()) {
                System.out.println(rs.getString(1) + ", " + rs.getString(2));
                System.out.print(rs.getObject(1).getClass().getName() + ", ");
                System.out.println(rs.getObject(2).getClass().getName());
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

            System.out.println("xxxxxxxxxxxxx getIndexInfo xxxxxxxxxxxxxxxxxx");
            rs = metaData.getIndexInfo(null, "TEST1", "T_TEST", false, true);
            while (rs.next()) {
                System.out.print(rs.getString("TABLE_CAT") + ", ");
                System.out.print(rs.getString("TABLE_SCHEM") + ", ");
                System.out.print(rs.getString("TABLE_NAME") + ", ");
                System.out.print(rs.getString("INDEX_NAME") + ", ");
                System.out.print(rs.getShort("TYPE") + ", ");
                System.out.print(rs.getInt("ORDINAL_POSITION") + ", ");
                System.out.print(rs.getBoolean("NON_UNIQUE") + ", ");
                System.out.print(rs.getString("INDEX_QUALIFIER") + ", ");
                System.out.print(rs.getString("COLUMN_NAME") + ", ");
                System.out.print(rs.getString("ASC_OR_DESC") + ", ");
                System.out.print(rs.getInt("CARDINALITY") + ", ");
                System.out.print(rs.getInt("PAGES") + ", ");
                System.out.println(rs.getString("FILTER_CONDITION"));
            }
            rs.close();


            System.out.println("@xxxxxxxxxxxxxxx getColumnPrivileges xxxxxxxxxxxxxxxx@");
            rs = metaData.getColumnPrivileges(null, "TEST1", "ACT_GE_BYTEARRAY", "%");
            while (rs.next()) {
                System.out.print(rs.getString("TABLE_CAT") + ", ");
                System.out.print(rs.getString("TABLE_SCHEM") + ", ");
                System.out.print(rs.getString("TABLE_NAME") + ", ");
                System.out.print(rs.getString("COLUMN_NAME") + ", ");
                System.out.print(rs.getString("GRANTOR") + ", ");
                System.out.print(rs.getString("GRANTEE") + ", ");
                System.out.print(rs.getString("PRIVILEGE") + ", ");
                System.out.println(rs.getString("IS_GRANTABLE"));
            }
            System.out.println("@xxxxxxxxxxxxxxx getTablePrivileges xxxxxxxxxxxxxxxx@");
            metaData.getTablePrivileges(null, "TEST1", "ACT_GE_BYTEARRAY");
            while (rs.next()) {
                System.out.print(rs.getString("TABLE_CAT") + ", ");
                System.out.print(rs.getString("TABLE_SCHEM") + ", ");
                System.out.print(rs.getString("TABLE_NAME") + ", ");
                System.out.print(rs.getString("GRANTOR") + ", ");
                System.out.print(rs.getString("GRANTEE") + ", ");
                System.out.print(rs.getString("PRIVILEGE") + ", ");
                System.out.println(rs.getString("IS_GRANTABLE"));
            }

            System.out.println("xxxxxxxxxxxxx getProcedures xxxxxxxxxxxxxxxxxx");
            rs = metaData.getProcedures(null, "TEST1", "TEST%");
            while (rs.next()) {
                System.out.print(rs.getString("PROCEDURE_CAT") + ", ");
                System.out.print(rs.getString("PROCEDURE_SCHEM") + ", ");
                System.out.print(rs.getString("PROCEDURE_NAME") + ", ");
                System.out.print(rs.getString("PROCEDURE_TYPE") + ", ");
                System.out.println(rs.getString("REMARKS"));
            }
            rs.close();

            System.out.println("xxxxxxxxxxxxx getProcedureColumns xxxxxxxxxxxxxxxxxx");
            rs = metaData.getProcedureColumns(null, "TEST1", "TEST%", "%");
            while (rs.next()) {
                System.out.print(rs.getString("PROCEDURE_CAT") + ", ");
                System.out.print(rs.getString("PROCEDURE_SCHEM") + ", ");
                System.out.print(rs.getString("PROCEDURE_NAME") + ", ");
                System.out.print(rs.getString("COLUMN_NAME") + ", ");
                System.out.print(rs.getShort("COLUMN_TYPE") + ", ");
                System.out.print(rs.getShort("DATA_TYPE") + ", ");
                System.out.print(rs.getString("TYPE_NAME") + ", ");
                System.out.print(rs.getInt("PRECISION") + ", ");
                System.out.print(rs.getInt("LENGTH") + ", ");
                System.out.print(rs.getShort("SCALE") + ", ");
                System.out.print(rs.getShort("RADIX") + ", ");
                System.out.print(rs.getShort("NULLABLE") + ", ");
                System.out.println(rs.getString("REMARKS"));
            }
            rs.close();

//            System.out.println("xxxxxxxxxxxxx prepareCall  xxxxxxxxxxxxxxxxxx");
//            call = connection.prepareCall("{call testProcedure(?,?,?)}");
//            ParameterMetaData parameterMetaData = call.getParameterMetaData();
//            System.out.println(parameterMetaData.getParameterCount());
//            for (int i = 0; i < parameterMetaData.getParameterCount(); i++) {
//                System.out.println(parameterMetaData.getParameterClassName(i) + ", " + 
//                        parameterMetaData.getParameterTypeName(i));
//            }
//            ResultSetMetaData rsmd = call.getMetaData();
//            for (int i = 0; i < rsmd.getColumnCount(); i++) {
//                System.out.println(rsmd.getColumnName(i) + ", " + rsmd.getColumnTypeName(i));
//            }
//            call.setInt(1, 1);
//            call.setInt(2, 10);
//            call.registerOutParameter(3, Types.INTEGER);
//            call.execute();
//            String returnValue = call.getString(3);
//            System.out.println("returnValue = " + returnValue);
//            call.close();

//            System.out.println("-----");
//            call = connection.prepareCall("{ call testCursor(?) }");
//            call.registerOutParameter(1, oracle.jdbc.OracleTypes.CURSOR);
//            call.execute();
//            rs = (ResultSet) call.getObject(1);
//            while (rs.next()) {
//                System.out.println(rs.getInt(1) + ", " + rs.getString(2) + ", " + rs.getDate(3));
//            }
//            rs.close();
//            call.close();

            System.out.println("xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx");
            rs = metaData.getCatalogs();
            while (rs.next()) {
                System.out.println(rs.getString(1));
            }

            System.out.println("xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx");
            rs = metaData.getSchemas();
            while (rs.next()) {
                System.out.println(rs.getString(1));
            }

            System.out.println("@xxxxxxxxxxxxxxx getTypeInfo xxxxxxxxxxxxxxxx@");
            TreeMap<Integer, List<String>> types = new TreeMap<Integer, List<String>>();
            rs = metaData.getTypeInfo();
            ResultSetMetaData rsm = rs.getMetaData();
            System.out.println(rsm.getColumnCount());
            while (rs.next()) {
                System.out.print(rs.getString("TYPE_NAME") + ", ");
                System.out.print(rs.getShort("DATA_TYPE") + ", ");
                System.out.print(rs.getInt("PRECISION") + ", ");
                System.out.print(rs.getString("LITERAL_PREFIX") + ", ");
                System.out.print(rs.getString("LITERAL_SUFFIX") + ", ");
                System.out.print(rs.getString("CREATE_PARAMS") + ", ");
                System.out.print(rs.getShort("NULLABLE") + ", ");
                System.out.print(rs.getBoolean("CASE_SENSITIVE") + ", ");
                System.out.print(rs.getShort("SEARCHABLE") + ", ");
                System.out.print(rs.getBoolean("UNSIGNED_ATTRIBUTE") + ", ");
                System.out.print(rs.getBoolean("FIXED_PREC_SCALE") + ", ");
                System.out.print(rs.getBoolean("AUTO_INCREMENT") + ", ");
                System.out.print(rs.getString("LOCAL_TYPE_NAME") + ", ");
                System.out.print(rs.getShort("MINIMUM_SCALE") + ", ");
                System.out.print(rs.getShort("MAXIMUM_SCALE") + ", ");
                System.out.print(rs.getInt("SQL_DATA_TYPE") + ", ");
                System.out.print(rs.getInt("SQL_DATETIME_SUB") + ", ");
                System.out.println(rs.getInt("NUM_PREC_RADIX"));

                Integer jdbcType = rs.getInt("DATA_TYPE");
                String typeName = rs.getString("TYPE_NAME");
                List<String> type = types.get(jdbcType);
                if (type == null) {
                    type = new ArrayList<String>();
                }
                type.add(typeName);
                types.put(jdbcType, type);
            }

            System.out.println("@xxxxxxxxxxxxxxx Type Class xxxxxxxxxxxxxxxx@");
            for (Map.Entry<Integer, List<String>> entry : types.entrySet()) {
                System.out.println(entry.getKey());
                System.out.println("\t" + entry.getValue());
            }

            System.out.println("@xxxxxxxxxxxxxxx getUDTs xxxxxxxxxxxxxxxx@");
            rs = metaData.getUDTs(null, "TEST1", "%", null);
            rsm = rs.getMetaData();
            System.out.println(rsm.getColumnCount());
            while (rs.next()) {
                System.out.print(rs.getString("TYPE_CAT") + ", ");
                System.out.print(rs.getString("TYPE_SCHEM") + ", ");
                System.out.print(rs.getString("TYPE_NAME") + ", ");
                System.out.print(rs.getString("CLASS_NAME") + ", ");
                System.out.print(rs.getString("DATA_TYPE") + ", ");
                //               System.out.print(rs.getShort("BASE_TYPE") + ", ");
                System.out.println(rs.getString("REMARKS"));
            }

            System.out.println("xxxxxxxxxxxxx 检索表中外键列引用的主键列的说明 xxxxxxxxxxxxxxxxxx");
            rs = metaData.getImportedKeys(null, "TEST1", "ACT_GE_BYTEARRAY");
            while (rs.next()) {
                System.out.print(rs.getString("PKTABLE_CAT") + ", ");
                System.out.print(rs.getString("PKTABLE_SCHEM") + ", ");
                System.out.print(rs.getString("PKTABLE_NAME") + ", ");
                System.out.println(rs.getString("PKCOLUMN_NAME") + ", ");
                System.out.print(rs.getString("FKTABLE_CAT") + ", ");
                System.out.print(rs.getString("FKTABLE_SCHEM") + ", ");
                System.out.print(rs.getString("FKTABLE_NAME") + ", ");
                System.out.print(rs.getString("FKCOLUMN_NAME") + ", ");
                System.out.println(rs.getShort("KEY_SEQ") + ", ");
                System.out.print(rs.getShort("UPDATE_RULE") + ", ");
                System.out.print(rs.getShort("DELETE_RULE") + ", ");
                System.out.print(rs.getString("FK_NAME") + ", ");
                System.out.print(rs.getString("PK_NAME") + ", ");
                System.out.println(rs.getShort("DEFERRABILITY") + "\n");
            }
            rs.close();

            System.out.println("xxxxxxxxxxxxx 检索引用给定表的主键列的外键列的说明 xxxxxxxxxxxxxxxxxx");
            rs = metaData.getExportedKeys(null, "TEST1", "ACT_GE_BYTEARRAY");
            while (rs.next()) {
                System.out.print(rs.getString("PKTABLE_CAT") + ", ");
                System.out.print(rs.getString("PKTABLE_SCHEM") + ", ");
                System.out.print(rs.getString("PKTABLE_NAME") + ", ");
                System.out.println(rs.getString("PKCOLUMN_NAME") + ", ");
                System.out.print(rs.getString("FKTABLE_CAT") + ", ");
                System.out.print(rs.getString("FKTABLE_SCHEM") + ", ");
                System.out.print(rs.getString("FKTABLE_NAME") + ", ");
                System.out.print(rs.getString("FKCOLUMN_NAME") + ", ");
                System.out.println(rs.getShort("KEY_SEQ") + ", ");
                System.out.print(rs.getShort("UPDATE_RULE") + ", ");
                System.out.print(rs.getShort("DELETE_RULE") + ", ");
                System.out.print(rs.getString("FK_NAME") + ", ");
                System.out.print(rs.getString("PK_NAME") + ", ");
                System.out.println(rs.getShort("DEFERRABILITY") + "\n");
            }
            rs.close();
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
