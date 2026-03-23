/*
 */
package com.hxf.lib.db.dialect.mysql;

import com.hxf.lib.db.dialect.ProductAnnotation;
import com.hxf.lib.db.dialect.def.DefaultDMLDialect;

/**
 * 类名: MySQLDMLDialect.java
 * 创建者: lu chang zhu<changzhu.lu@audaque.com>
 * 时间: 2013-4-7, 17:30:43
 */
@ProductAnnotation(productName = "MySQL")
public class MySQLDMLDialect extends DefaultDMLDialect {

//    @Override
//    public String buildSequenceUpdateSQL(String sequenceName) {
//        return SequenceGenerator.updateLastValueSQL(sequenceName);
//    }
}
