/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package com.hxf.lib.db.dialect.sqlserver;

import com.hxf.lib.db.dialect.ProductAnnotation;
import com.hxf.lib.db.dialect.def.DefaultDQLDialect;

/**
 * 类名称： SQLServerDQLDialect
 * 描述：
 * 
 * 创建：   changzhu.lu, 2013-3-29 13:44:06
 *
 * 修订历史：（降序）
 * BugID/BacklogID  -  开发人员  日期
 * #  
 */
@ProductAnnotation(productName = "Microsoft SQL Server")
public class SQLServerDQLDialect extends DefaultDQLDialect {

    @Override
    public String buildPageSQL(String sql, long offset, long limit) {
        StringBuilder sb = new StringBuilder();
        sb.append("SELECT * FROM (SELECT ROW_NUMBER() OVER(ORDER BY GETDATE()) RN, A.* FROM (");
        sb.append(sql);
        sb.append(") A) DVIEW WHERE RN<");
        sb.append(offset + limit);
        sb.append("AND RN>=");
        sb.append(offset);

        return sb.toString();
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
