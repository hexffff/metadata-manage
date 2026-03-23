/*
 * 
//*******************************************************     
//**版权所有 2011-2013 深圳市华傲数据技术有限公司
//**任何人或组织未经授权，不能修改代码     
//*******************************************************       
 */
package com.hxf.lib.db.dialect.hbase;

import com.hxf.lib.db.dialect.ProductAnnotation;
import com.hxf.lib.db.dialect.def.DefaultDDLDialect;

/**
 * @Description: HBaseDDL   
 * @Title:  HBaseDDLDialect.java   
 * @Package com.hxf.lib.db.dialect.hbase
 * @author: huafu.su     
 * @date: 2020年2月21日 下午1:51:44
 */
@ProductAnnotation(productName = "HWHBase")
public class HBaseDDLDialect extends DefaultDDLDialect {
//    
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
