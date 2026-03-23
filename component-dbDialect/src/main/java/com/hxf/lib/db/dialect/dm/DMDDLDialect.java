/*
 * 
 */
package com.hxf.lib.db.dialect.dm;


import com.hxf.lib.db.dialect.ProductAnnotation;
import com.hxf.lib.db.dialect.def.DefaultDDLDialect;
import com.hxf.lib.db.metamodel.Table;

/**
 * @Description: TODO   
 * @Title:  DMDDLDialect.java   
 * @Package com.hxf.lib.db.dialect.dm
 * @author: huafu.su     
 * @date: 2021年4月20日 上午9:57:14
 */
@ProductAnnotation(productName = "DM DBMS")
public class DMDDLDialect extends DefaultDDLDialect {

    @Override
    public String createLikeTableSQL(Table sourceTable, Table targetTable) {
        if (sourceTable == null) {
            throw new NullPointerException("source tale object is null");
        }
        if (targetTable == null) {
            throw new NullPointerException("target  tale object is null");
        }
        StringBuilder sb = new StringBuilder();
        sb.append("CREATE TABLE ");
        sb.append(targetTable.getName());
        sb.append(" AS SELECT * FROM ");
        sb.append(sourceTable.getName());
        sb.append(" where 1=2 ");

        return sb.toString();
    }
}
