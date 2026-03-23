/*
 * 
 */
package com.hxf.lib.db.metamodel;

import com.hxf.lib.core.exception.UuException;

/**
 * 类名称： UuDBException
 * 描述：
 * 
 * 创建：   changzhu.lu, 2013-4-1 16:06:05
 *
 * 修订历史：（降序）
 * BugID/BacklogID  -  开发人员  日期
 * #  
 */
public class UuDBException extends UuException {

    public UuDBException(String errorCode, Object... params) {
        super(errorCode, params);
    }

    public UuDBException(String errorCode) {
        super(errorCode);
    }

    public UuDBException(Throwable throwable, String errorCode, Object... params) {
        super(throwable, errorCode, params);
    }
}