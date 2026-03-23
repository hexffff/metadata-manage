package com.hxf.lib.db.dialect.teradata;


import com.hxf.lib.db.dialect.ProductAnnotation;
import com.hxf.lib.db.dialect.def.DefaultDDLDialect;

/**
 * @author yd
 */
@ProductAnnotation(productName = "Teradata")
public class TeradataDDLDialect extends DefaultDDLDialect {

//    @Override
//    public String createLikeTableSQL(Table sourceTable, Table targetTable) {
//        if (sourceTable == null) {
//            throw new NullPointerException("source tale object is null");
//        }
//        if (targetTable == null) {
//            throw new NullPointerException("target  tale object is null");
//        }
//        StringBuilder sb = new StringBuilder();
//        sb.append("CREATE TABLE ");
//        sb.append(targetTable.getName());
//        sb.append(" AS ");
//        sb.append(sourceTable.getName());
//        sb.append(" WITH NO DATA");
//
//        return sb.toString();
//    }
}
