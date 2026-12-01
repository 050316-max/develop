package com.campus.lab.common;

/** 统一 API 响应体：{"code":0,"msg":"ok","data":...} */
public final class Api {

    private Api() {
    }

    public static String ok() {
        return ok(null);
    }

    public static String ok(Object data) {
        return "{\"code\":0,\"msg\":\"ok\",\"data\":" + Json.value(data) + "}";
    }

    public static String fail(int code, String msg) {
        return "{\"code\":" + code + ",\"msg\":" + Json.quote(msg == null ? "操作失败" : msg) + ",\"data\":null}";
    }

    public static String fail(String msg) {
        return fail(400, msg);
    }
}
