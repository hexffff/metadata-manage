package com.hxf.lib.db.dialect.hbase;

import com.hxf.lib.db.dialect.ProductAnnotation;
import com.hxf.lib.db.dialect.def.DefaultDQLDialect;
import com.hxf.lib.db.metamodel.Table;

/**
 * @Description: HBaseDQL   
 * @Title:  HBaseDQLDialect.java   
 * @Package com.hxf.lib.db.dialect.hbase
 * @author: huafu.su     
 * @date: 2020年2月21日 下午1:50:18
 */
@ProductAnnotation(productName = "HWHBase")
public class HBaseDQLDialect extends DefaultDQLDialect {

    @Override
    public String buildTopNSQL(Table table, String colName, long N, String condition) {
        if (table == null) {
            throw new NullPointerException("table object is null");
        }
        StringBuilder sb = new StringBuilder();
        sb.append("SELECT DISTINCT ");
        sb.append(colName);
        sb.append(" FROM ");
        sb.append(table.getName());

        if (condition != null && condition.length() > 0) {
            sb.append(" WHERE ");
            sb.append(condition);
        }
        sb.append(" ORDER BY ");
        sb.append(colName);
        sb.append(" desc LIMIT 0,");
        sb.append(N);

        return sb.toString();
    }

    @Override
    public String buildBottomNSQL(Table table, String colName, long N, String condition) {
        if (table == null) {
            throw new NullPointerException("table object is null");
        }
        StringBuilder sb = new StringBuilder();
        sb.append("SELECT DISTINCT ");
        sb.append(colName);
        sb.append(" FROM ");
        sb.append(table.getName());

        if (condition != null && condition.length() > 0) {
            sb.append(" WHERE ");
            sb.append(condition);
        }
        sb.append(" ORDER BY ");
        sb.append(colName);
        sb.append(" LIMIT 0,");
        sb.append(N);

        return sb.toString();
    }

    @Override
    public String buildPageSQL(String sql, long offset, long limit) {
        if (limit > 0) {
            sql += " LIMIT " + limit;
        } else {
            sql += " LIMIT 0";
        }
        if (offset > 0) {
            sql += " OFFSET " + (offset-1);
        } else {
            sql += " OFFSET 10";
        }

        return sql;
    }
    
    @Override
    public String buildCountSQLBySQL(String sql, String colName, String asName) {
        if (sql == null) {
            throw new NullPointerException(" sql is null");
        }
        StringBuilder sb = new StringBuilder();
        sb.append("SELECT COUNT(");
        sb.append(colName);
        sb.append(")");

        if (asName != null && asName.length() > 0) {
            sb.append(" AS ");
            sb.append(asName);
        }
        sb.append(" FROM (");
        sb.append(sql);
        sb.append(") CO");

        return sb.toString();
    }
    
//    @Override
//    public String buildNextSequenceValueSQL(String sequenceName) {
//        return SequenceGenerator.lastValueSQL(sequenceName);
//    }
//    
//    @Override
//    public String buildQuerySequenceInfoSQL(String sequenceName) {
//        return SequenceGenerator.querySQL(sequenceName);
//    }
}
