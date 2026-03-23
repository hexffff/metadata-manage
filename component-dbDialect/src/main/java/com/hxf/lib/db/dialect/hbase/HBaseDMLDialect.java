/*
 */
package com.hxf.lib.db.dialect.hbase;

import com.hxf.lib.db.dialect.ProductAnnotation;
import com.hxf.lib.db.dialect.def.DefaultDMLDialect;

/**
 * @Description: HBaseDML   
 * @Title:  HBaseDMLDialect.java   
 * @Package com.hxf.lib.db.dialect.hbase
 * @author: huafu.su     
 * @date: 2020年2月21日 下午1:52:01
 */
@ProductAnnotation(productName = "HWHBase")
public class HBaseDMLDialect extends DefaultDMLDialect {

//    @Override
//    public String buildSequenceUpdateSQL(String sequenceName) {
//        return SequenceGenerator.updateLastValueSQL(sequenceName);
//    }
}
