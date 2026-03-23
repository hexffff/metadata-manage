package com.hxf.service.exception;

public final class ErrorCodes {

    public static final int INVALID_REQUEST = 1001;
    public static final int DATASOURCE_NOT_FOUND = 1002;
    public static final int DATASOURCE_CONNECT_FAILED = 1003;
    public static final int DIALECT_NOT_FOUND = 1004;
    public static final int METADATA_QUERY_FAILED = 1005;
    public static final int SQL_GENERATE_FAILED = 1006;
    public static final int UNSUPPORTED_DATABASE_TYPE = 1007;

    private ErrorCodes() {
    }
}
