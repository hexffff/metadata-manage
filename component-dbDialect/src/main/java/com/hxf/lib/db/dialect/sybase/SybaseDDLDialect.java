package com.hxf.lib.db.dialect.sybase;

import com.hxf.lib.db.dialect.ProductAnnotation;
import com.hxf.lib.db.dialect.def.DefaultDDLDialect;

/**
 * 类名称： SybaseDDLDialect
 * 描述：
 * 
 * 创建：   XUEWENPAN, 2013-4-19 17:27:01
 *
 * 修订历史：（降序）
 * BugID/BacklogID/描述  -  开发人员  日期
 * #  
 */
@ProductAnnotation(productName = "Adaptive Server Enterprise")
public class SybaseDDLDialect extends DefaultDDLDialect {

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
