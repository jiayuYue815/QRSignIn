package com.qrsignin.model;

import java.io.Serializable;

/**
 * 签到结果 - 统一返回对象
 *
 * 这是前后端交互的统一响应格式。
 * 无论请求成功还是失败，都返回同一个结构的JSON对象。
 *
 * 设计思想：
 *   1. 统一接口（Uniform Interface）：REST风格的核心约束之一
 *   2. 前端只需要一套解析逻辑，不需要根据不同接口写不同的解析代码
 *   3. code 字段让前端快速判断成功/失败，message 提供人类可读的描述
 */
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 状态码：200=成功，其他=失败 */
    private int code;

    /** 提示信息 */
    private String message;

    /** 数据载体 */
    private T data;

    private Result() {
    }

    /**
     * 成功 - 带数据
     */
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.code = 200;
        result.message = "操作成功";
        result.data = data;
        return result;
    }

    /**
     * 成功 - 带消息和数据
     */
    public static <T> Result<T> success(String message, T data) {
        Result<T> result = new Result<>();
        result.code = 200;
        result.message = message;
        result.data = data;
        return result;
    }

    /**
     * 失败 - 带消息
     */
    public static <T> Result<T> error(String message) {
        Result<T> result = new Result<>();
        result.code = 500;
        result.message = message;
        return result;
    }

    /**
     * 失败 - 带状态码和消息
     */
    public static <T> Result<T> error(int code, String message) {
        Result<T> result = new Result<>();
        result.code = code;
        result.message = message;
        return result;
    }

    // ---- Getter / Setter ----

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
