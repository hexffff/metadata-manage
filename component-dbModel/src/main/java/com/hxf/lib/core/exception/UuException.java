package com.hxf.lib.core.exception;

import com.hxf.lib.core.i18n.MessageResource;
import lombok.Data;

import java.util.Locale;

/**
 * @author: hexiaofei
 * @date: 2025-02-07 15:50
 */

@Data
public class UuException extends BaseException{

    private final static String SUBFIX_DETAIL = ".detail";

    private String errorCode;

    private Object[] params;

    public UuException(String errorCode,Object... params){
        this.errorCode = errorCode;
        this.params = params;
    }

    public UuException(String errorCode){
        this.errorCode = errorCode;
    }

    public UuException(long errorCode,Object... params){
        this(Long.toString(errorCode),params);
    }

    public UuException(int errorCode,Object... params){
        this(Integer.toString(errorCode),params);
    }

    public UuException(Throwable throwable, String errorCode, Object... params) {
        super(throwable);
        this.errorCode = errorCode;
        this.params = params;
    }

    public UuException(Throwable throwable, long errorCode, Object... params) {
        super(throwable);
        this.errorCode = Long.toString(errorCode);
        this.params = params;
    }

    public UuException(Throwable throwable, int errorCode, Object... params) {
        super(throwable);
        this.errorCode = Integer.toString(errorCode);
        this.params = params;
    }

    public String getErrorMessage(Locale locale) {
        return MessageResource.getInstance().getMessage(errorCode, locale, params);
    }
}
