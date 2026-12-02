package com.wanshi.forum.common;

import org.springframework.http.HttpStatus;

/**
 * 统一业务错误码：code 给前端判断，message 给用户看，status 给 HTTP 层。
 */
public enum ErrorCode {

    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "请求参数不合法"),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "请先登录"),
    BAD_CREDENTIALS(HttpStatus.UNAUTHORIZED, "用户名或密码错误"),
    FORBIDDEN(HttpStatus.FORBIDDEN, "没有权限执行该操作"),
    USER_MUTED(HttpStatus.FORBIDDEN, "账号已被禁言，暂时无法发言"),
    NOT_FOUND(HttpStatus.NOT_FOUND, "资源不存在"),
    USERNAME_TAKEN(HttpStatus.CONFLICT, "用户名已被占用"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "服务器开小差了，请稍后再试");

    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }
}
