/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package com.hxf.lib.db.dialect.sybase;

import com.hxf.lib.db.dialect.ProductAnnotation;
import com.hxf.lib.db.dialect.def.DefaultDQLDialect;

/**
 * 类名称： SybaseDQLDialect
 * 描述：
 * 
 * 创建：   changzhu.lu, 2013-3-29 13:48:54
 *
 * 修订历史：（降序）
 * BugID/BacklogID  -  开发人员  日期
 * #  
 */
@ProductAnnotation(productName = "Adaptive Server Enterprise")
public class SybaseDQLDialect extends DefaultDQLDialect {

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
