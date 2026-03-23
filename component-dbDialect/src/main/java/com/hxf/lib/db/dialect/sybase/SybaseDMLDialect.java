package com.hxf.lib.db.dialect.sybase;

import com.hxf.lib.db.dialect.ProductAnnotation;
import com.hxf.lib.db.dialect.def.DefaultDMLDialect;

/**
 * 类名称： SybaseDMLDialect
 * 描述：
 * 
 * 创建：   XUEWENPAN, 2013-4-19 17:28:18
 *
 * 修订历史：（降序）
 * BugID/BacklogID/描述  -  开发人员  日期
 * #  
 */
@ProductAnnotation(productName = "Adaptive Server Enterprise")
public class SybaseDMLDialect extends DefaultDMLDialect {

//    @Override
//    public String buildSequenceUpdateSQL(String sequenceName) {
//        return SequenceGenerator.updateLastValueSQL(sequenceName);
//    }
}
