package com.hxf.lib.db.dialect.teradata;

import com.hxf.lib.db.dialect.ProductAnnotation;
import com.hxf.lib.db.dialect.def.DefaultDQLDialect;
import com.hxf.lib.db.metamodel.Table;

/**
 * @author yd
 */
@ProductAnnotation(productName = "Teradata")
public class TeradataDQLDialect extends DefaultDQLDialect {

    /*
     * 貌似不支持 SELECT DISTINCT TOP N
     */
    @Override
    public String buildTopNSQL(Table table, String colName, long N, String condition) {
        if (table == null) {
            throw new NullPointerException("table object is null");
        }
        StringBuilder sb = new StringBuilder();
        sb.append("SELECT TOP ");
        sb.append(N);
        sb.append(" ");
        sb.append(colName);
        sb.append(" FROM ");
        sb.append(table.getFullName());

        if (condition != null && condition.length() > 0) {
            sb.append(" WHERE ");
            sb.append(condition);
        }
        sb.append(" ORDER BY ");
        sb.append(colName);
        sb.append(" DESC ");

        return sb.toString();
    }

    @Override
    public String buildBottomNSQL(Table table, String colName, long N, String condition) {
        if (table == null) {
            throw new NullPointerException("table object is null");
        }

        StringBuilder sb = new StringBuilder();
        sb.append("SELECT TOP ");
        sb.append(N);
        sb.append(" ");
        sb.append(colName);
        sb.append(" FROM ");
        sb.append(table.getFullName());
        if (condition != null && condition.length() > 0) {
            sb.append(" WHERE ");
            sb.append(condition);
        }
        sb.append(" ORDER BY ");
        sb.append(colName);

        return sb.toString();
    }

    /*
    SEL RANK(custID), custID 
    FROM mydatabase.tblcustomer
    QUALIFY RANK(custID) < 1000 AND RANK(custID) > 900
    ORDER BY custID;
     * 
    SELECT ROW_NUMBER() OVER (ORDER BY custID) AS RowNum_ , custID
    FROM myDatabase.myCustomers
    QUALIFY RowNum_ BETWEEN 900 and 1000;
     */
    @Override
    public String buildPageSQL(String sql, long offset, long limit) {
        StringBuilder sb = new StringBuilder();
        if (limit <= 0) {
            if (offset <= 1) {
                sb.append(sql);
            } else {
                sb.append("SELECT ROW_NUMBER() AS RowNum_ FROM (");
                sb.append(sql);
                sb.append(") A ");
                sb.append("QUALIFY RowNum_ >= ");
                sb.append(offset);
            }
        } else {
            if (offset <= 1) {
                sb.append("SELECT ROW_NUMBER() AS RowNum_ FROM (");
                sb.append(sql);
                sb.append(") A ");
                sb.append("QUALIFY RowNum_ <= ");
                sb.append(limit);
            } else {
                sb.append("SELECT ROW_NUMBER() AS RowNum_ FROM (");
                sb.append(sql);
                sb.append(") A ");
                sb.append("QUALIFY RowNum_ BETWEEN ");
                sb.append(offset);
                sb.append(" AND ");
                sb.append(offset + limit);
            }
        }

        return sb.toString();
    }
}
