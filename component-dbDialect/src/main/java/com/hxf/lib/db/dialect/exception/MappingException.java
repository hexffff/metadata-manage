/*
 * 
//*******************************************************     
//**版权所有 2011-2013 深圳市华傲数据技术有限公司
//**任何人或组织未经授权，不能修改代码     
//*******************************************************       
 */
package com.hxf.lib.db.dialect.exception;

import com.hxf.lib.core.exception.UuException;

/**
 * 类名: MappingException.java
 * 创建者: lu chang zhu<changzhu.lu@audaque.com>
 * 时间: 2013-4-12, 10:56:28
 */
public class MappingException extends UuException {

    public MappingException(String errorCode, Object... params) {
        super(errorCode, params);
    }

    /**
     * 构造器
     * @param errorCode    错误码
     */
    public MappingException(String errorCode) {
        super(errorCode);
    }

    /**
     * 构造器
     * @param throwable    嵌套异常
     * @param errorCode    错误码
     * @param params   参数
     */
    public MappingException(Throwable throwable, String errorCode, Object... params) {
        super(throwable, errorCode, params);
    }
}
