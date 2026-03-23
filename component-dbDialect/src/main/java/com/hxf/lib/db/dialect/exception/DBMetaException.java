package com.hxf.lib.db.dialect.exception;

import java.sql.SQLException;

public class DBMetaException extends Exception {

    private static final long serialVersionUID = 3424948223257267142L;

    public DBMetaException(String message) {
        super(message);
    }

    public DBMetaException(final String reason, final Throwable cause) {
        super(reason, cause);
    }
    
    public DBMetaException(final String reason, final SQLException cause) {
        super(reason, cause);
    }
}
