package com.digital.culture.common.result;

import lombok.Data;

/**
 * 统一返回结果类
 */
@Data
public class Result<T> {
    private Integer code; // 1-成功，0-失败
    private String msg; // 提示信息
    private T data; // 返回数据

    // 成功（无数据）
    public static <T> Result<T> success() {
        Result<T> result = new Result<>();
        result.setCode(1);
        return result;
    }

    // 成功（有数据）
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(1);
        result.setData(data);
        result.setMsg("操作成功");
        return result;
    }

    // 成功（有数据和自定义消息）
    public static <T> Result<T> success(String msg, T data) {
        Result<T> result = new Result<>();
        result.setCode(1);
        result.setData(data);
        result.setMsg(msg);
        return result;
    }

    // 失败
    public static <T> Result<T> fail(String msg) {
        Result<T> result = new Result<>();
        result.setCode(0);
        result.setMsg(msg);
        return result;
    }
}