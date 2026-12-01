package com.campus.lab.common;

/** 数据访问异常（包装 SQLException，避免每层都写 throws）。 */
public class DbException extends RuntimeException {

    public DbException(String message) {
        super(message);
    }

    public DbException(String message, Throwable cause) {
        super(message, cause);
    }
}
