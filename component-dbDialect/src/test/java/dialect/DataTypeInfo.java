/*
 * 
 */
package dialect;

/**
 * 类名称： DataTypeInfo
 * 描述：
 * 
 * 创建：   changzhu.lu, 2013-4-1 16:06:05
 *
 * 修订历史：（降序）
 * BugID/BacklogID  -  开发人员  日期
 * #  
 */
public class DataTypeInfo {

    public static void main(String[] args) throws Exception {
//        Class.forName("oracle.jdbc.driver.OracleDriver");
//        Connection conn = DriverManager.getConnection("jdbc:oracle:thin:@//192.168.1.184:1521/orcl", "test1", "test1");
//        Class.forName("org.postgresql.Driver");
//        Connection conn = DriverManager.getConnection("jdbc:postgresql://192.168.1.184:5432/test", "test1", "test1");
//        Class.forName("com.mysql.jdbc.Driver");
//        Connection conn = DriverManager.getConnection("jdbc:mysql://192.168.1.184:3306/test", "test1", "test1");
//        Class.forName("com.ibm.db2.jcc.DB2Driver");
//        Connection conn = DriverManager.getConnection("jdbc:db2://192.168.1.181:50000/test", "dbtest1", "dbtest1");
//        Class.forName("com.sybase.jdbc4.jdbc.SybDriver");
//        Connection conn = DriverManager.getConnection("jdbc:sybase:Tds:192.168.1.184:5000?ServiceName=test", "test1", "test123");
//        Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
//        Connection conn = DriverManager.getConnection("jdbc:sqlserver://192.168.1.161:1433;DatabaseName=testsql2005", "test1", "test1");
//        Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
       /* Connection conn = DriverManager.getConnection("jdbc:sqlite://d:/test.db", "", "");
        

        ResultSet rs = conn.getMetaData().getTypeInfo();

        int i = 1;
        while (rs.next()) {

            if(rs.getInt(2) == 1111 || rs.getInt(2)==2002 || rs.getInt(2)==2003){
                continue;
            }
            StringBuilder sb = new StringBuilder("ColumnDataType dataType" + i++ + " = registerColumnDataType(");
            sb.append("\"").append(rs.getString(1)).append("\", ");//名称不会为空
            sb.append(rs.getInt(2)).append(", ");
            sb.append(rs.getInt(3)).append(", ");
            sb.append("\"").append(rs.getString(4) == null ? "" : rs.getString(4)).append("\", ");
            sb.append("\"").append(rs.getString(5) == null ? "" : rs.getString(5)).append("\", ");
            sb.append("\"").append(rs.getString(6) == null ? "" : rs.getString(6)).append("\", ");
            sb.append(rs.getBoolean(7)).append(", ");
            sb.append(rs.getBoolean(8)).append(", ");
            String searchableType = "";
            short searchable = rs.getShort(9);
            switch (searchable) {
                case 0:
                    searchableType = "SearchableType.predNone";
                    break;
                case 1:
                    searchableType = "SearchableType.predChar";
                    break;
                case 2:
                    searchableType = "SearchableType.predBasic";
                    break;
                case 3:
                    searchableType = "SearchableType.searchable";
                    break;
            }
            sb.append(searchableType).append(", ");
            sb.append(rs.getBoolean(10)).append(", ");
            sb.append(rs.getBoolean(11)).append(", ");
            sb.append(rs.getBoolean(12)).append(", ");
            sb.append("\"").append(rs.getString(13) == null ? "" : rs.getString(13)).append("\", ");
            sb.append(rs.getShort(14)).append(", ");
            sb.append(rs.getShort(15)).append(", ");
            sb.append(rs.getInt(18)).append(", ");
            sb.append("null").append(", ");
            sb.append("AdqType.ObjectType").append("); ");

            System.out.println(sb.toString());
        }

        conn.close();*/
    }
    
    //registerWriteType(AdqType.Array ,dataType1);
    //registerWriteType(AdqType.BigDecimal ,dataType1);
    //registerWriteType(AdqType.BigInteger ,dataType1);
    //registerWriteType(AdqType.Blob ,dataType1);
    //registerWriteType(AdqType.Boolean ,dataType1);
    //registerWriteType(AdqType.Byte ,dataType1);
    //registerWriteType(AdqType.Bytes ,dataType1);
    //registerWriteType(AdqType.Char ,dataType1);
    //registerWriteType(AdqType.Clob ,dataType1);
    //registerWriteType(AdqType.Date ,dataType1);
    //registerWriteType(AdqType.Double ,dataType1);
    //registerWriteType(AdqType.Float ,dataType1);
    //registerWriteType(AdqType.InputStream ,dataType1);
    //registerWriteType(AdqType.Int ,dataType1);
    //registerWriteType(AdqType.Interval ,dataType1);
    //registerWriteType(AdqType.Long ,dataType1);
    //registerWriteType(AdqType.NClob ,dataType1);
    //registerWriteType(AdqType.Null ,dataType1);
    //registerWriteType(AdqType.Object ,dataType1);
    //registerWriteType(AdqType.Reader ,dataType1);
    //registerWriteType(AdqType.Ref ,dataType1);
    //registerWriteType(AdqType.RowId ,dataType1);
    //registerWriteType(AdqType.SQLXML ,dataType1);
    //registerWriteType(AdqType.Short ,dataType1);
    //registerWriteType(AdqType.String ,dataType1);
    //registerWriteType(AdqType.Struct ,dataType1);
    //registerWriteType(AdqType.Time ,dataType1);
    //registerWriteType(AdqType.Timestamp ,dataType1);
    //registerWriteType(AdqType.URL ,dataType1);
    
    //// standard sql92 functions (can be overridden by subclasses)
    //registerFunction(AdqFunction.substring, new SQLFunctionTemplate(AdqType.StringType, "substring('?1', ?2, ?3)"));
    //registerFunction(AdqFunction.locate, new SQLFunctionTemplate(AdqType.IntType, "locate(?1, ?2, ?3)"));
    //registerFunction(AdqFunction.trim, new SQLFunctionTemplate(AdqType.StringType, "trim(?1, ?2, ?3, ?4)"));
    //registerFunction(AdqFunction.length, new StandardSQLFunction("length", AdqType.IntType));
    //registerFunction(AdqFunction.bit_length, new StandardSQLFunction("bit_length", AdqType.IntType));
    //registerFunction(AdqFunction.coalesce, new StandardSQLFunction("coalesce"));
    //registerFunction(AdqFunction.nullif, new StandardSQLFunction("nullif"));
    //registerFunction(AdqFunction.abs, new StandardSQLFunction("abs"));
    //registerFunction(AdqFunction.mod, new StandardSQLFunction("mod", AdqType.IntType));
    //registerFunction(AdqFunction.sqrt, new StandardSQLFunction("sqrt", AdqType.DoubleType));
    //registerFunction(AdqFunction.upper, new StandardSQLFunction("upper"));
    //registerFunction(AdqFunction.lower, new StandardSQLFunction("lower"));
    //registerFunction(AdqFunction.cast, new CastFunction());
    //registerFunction(AdqFunction.extract, new SQLFunctionTemplate(AdqType.IntType, "extract(?1, ?2, ?3)"));
    //
    ////map second/minute/hour/day/month/year to ANSI extract(), override on subclasses
    //registerFunction(AdqFunction.second, new SQLFunctionTemplate(AdqType.IntType, "extract(second from ?1)"));
    //registerFunction(AdqFunction.minute, new SQLFunctionTemplate(AdqType.IntType, "extract(minute from ?1)"));
    //registerFunction(AdqFunction.hour, new SQLFunctionTemplate(AdqType.IntType, "extract(hour from ?1)"));
    //registerFunction(AdqFunction.day, new SQLFunctionTemplate(AdqType.IntType, "extract(day from ?1)"));
    //registerFunction(AdqFunction.month, new SQLFunctionTemplate(AdqType.IntType, "extract(month from ?1)"));
    //registerFunction(AdqFunction.year, new SQLFunctionTemplate(AdqType.IntType, "extract(year from ?1)"));
}
