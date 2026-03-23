/*
 * 
//*******************************************************     
//**版权所有 2011-2013 深圳市华傲数据技术有限公司
//**任何人或组织未经授权，不能修改代码     
//*******************************************************       
 */
package com.hxf.lib.db.dialect.sqlserver;

import com.hxf.lib.db.dialect.ProductAnnotation;
import com.hxf.lib.db.dialect.def.DefaultDDLDialect;

/**
 * 类名: SQLServerDDLDialect.java
 * 创建者: lu chang zhu<changzhu.lu@audaque.com>
 * 时间: 2013-4-19, 13:48:04
 */
@ProductAnnotation(productName = "Microsoft SQL Server")
public class SQLServerDDLDialect extends DefaultDDLDialect {

//    @Override
//    public String createSequenceSQL(Sequence sequence) {
//        return SequenceGenerator.buildSequenceSQL(sequence);
//    }
//
//    @Override
//    public String dropSequenceSQL(Sequence sequence) {
//        return SequenceGenerator.deleteSequenceSQL(sequence);
//    }
}
