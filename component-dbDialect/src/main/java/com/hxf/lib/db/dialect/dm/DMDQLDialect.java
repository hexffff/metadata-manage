package com.hxf.lib.db.dialect.dm;


import com.hxf.lib.db.dialect.ProductAnnotation;
import com.hxf.lib.db.dialect.def.DefaultDQLDialect;
import com.hxf.lib.db.metamodel.Table;

/**
 * @Description: TODO   
 * @Title:  DMDQLDialect.java   
 * @Package com.hxf.lib.db.dialect.dm
 * @author: huafu.su     
 * @date: 2021年4月20日 上午9:57:50
 */
@ProductAnnotation(productName = "DM DBMS")
public class DMDQLDialect extends DefaultDQLDialect {

    @Override
    public String buildTopNSQL(Table table, String colName, long N, String condition) {
        if (table == null) {
            throw new NullPointerException("table object is null");
        }

        StringBuilder sb = new StringBuilder();
        sb.append("SELECT ");
        sb.append(colName);
        sb.append(" FROM ");
        sb.append("(SELECT DISTINCT ");
        sb.append(colName);
        sb.append(" FROM ");
        sb.append(table.getFullName());

        if (condition != null && condition.length() > 0) {
            sb.append(" WHERE ");
            sb.append(condition);
        }
        sb.append(" ORDER BY ");
        sb.append(colName);
        sb.append(" DESC ) ");
        sb.append("WHERE ROWNUM <= ");
        sb.append(N);

        return sb.toString();
    }

    @Override
    public String buildBottomNSQL(Table table, String colName, long N, String condition) {
        if (table == null) {
            throw new NullPointerException("table object is null");
        }

        StringBuilder sb = new StringBuilder();
        sb.append("SELECT ");
        sb.append(colName);
        sb.append(" FROM ");
        sb.append("(SELECT DISTINCT ");
        sb.append(colName);
        sb.append(" FROM ");
        sb.append(table.getFullName());

        if (condition != null && condition.length() > 0) {
            sb.append(" WHERE ");
            sb.append(condition);
        }

        sb.append(" ORDER BY ");
        sb.append(colName);
        sb.append(" ) WHERE ROWNUM <= ");
        sb.append(N);

        return sb.toString();
    }

    @Override
    public String buildPageSQL(String sql, long offset, long limit) {
        StringBuilder sb = new StringBuilder();
        if (limit <= 0) {
            if (offset <= 1) {
                sb.append(sql);
            } else {
                sb.append("SELECT * FROM (SELECT A.*, ROWNUM RN FROM (");
                sb.append(sql);
                sb.append(") A ");
                sb.append(") DVIEW WHERE RN >= ");
                sb.append(offset);
            }
        } else {
            if (offset <= 1) {
                sb.append("SELECT * FROM ( ");
                sb.append(sql);
                sb.append(") A WHERE ROWNUM <= ");
                sb.append(limit);
            } else {
                sb.append("SELECT * FROM (SELECT A.*, ROWNUM RN FROM (");
                sb.append(sql);
                sb.append(") A WHERE ROWNUM < ");
                sb.append(limit + offset);
                sb.append(") DVIEW WHERE RN >= ");
                sb.append(offset);
            }
        }

        return sb.toString();
    }
}
