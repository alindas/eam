package com.eam.common.core;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一响应结果类
 *
 * 【设计思想】
 * 前后端分离项目中，后端所有接口都需要返回统一格式的JSON数据，
 * 这样前端可以用统一的方式处理响应。
 *
 * 标准格式：
 * {
 *   "code": 200,           // 状态码（200成功，其他为失败）
 *   "msg": "操作成功",      // 提示信息
 *   "data": { ... }        // 实际数据（可以是对象、数组、null等）
 * }
 *
 * 【泛型 <T> 说明】
 * 使用泛型可以让data字段适应各种类型的数据：
 * - Result<User>：data是User对象
 * - Result<List<User>>：data是User列表
 * - Result<Void>：data为空（无需返回数据的场景）
 *
 * @param <T> data字段的数据类型
 */
@Data  // Lombok注解：自动生成getter/setter/toString/equals/hashCode方法
public class Result<T> implements Serializable {

    /**
     * 【Serializable接口】
     * Java的序列化接口，实现它表示这个类的对象可以被转换为字节流
     * （便于网络传输或持久化存储）
     * serialVersionUID 是序列化版本号，用于反序列化时校验一致性
     */
    private static final long serialVersionUID = 1L;

    /** 状态码：200表示成功 */
    private int code;

    /** 提示信息 */
    private String msg;

    /** 返回的数据 */
    private T data;

    /**
     * 成功响应（不带数据）
     * 用法：return Result.success();
     */
    public static <T> Result<T> success() {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMsg("操作成功");
        return result;
    }

    /**
     * 成功响应（带数据）
     * 用法：return Result.success(user);
     *
     * @param data 要返回的数据
     */
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMsg("操作成功");
        result.setData(data);
        return result;
    }

    /**
     * 成功响应（只带消息，不带数据）
     * 用法：return Result.successMsg("删除成功");
     * 返回 Result<Void>，适用于增删改等无返回数据的操作
     */
    public static Result<Void> successMsg(String msg) {
        Result<Void> result = new Result<>();
        result.setCode(200);
        result.setMsg(msg);
        return result;
    }

    /**
     * 成功响应（带自定义消息和数据）
     * 用法：return Result.success("创建成功", newUser);
     */
    public static <T> Result<T> success(String msg, T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMsg(msg);
        result.setData(data);
        return result;
    }

    /**
     * 失败响应（只带消息）
     * 用法：return Result.error("用户名已存在");
     */
    public static <T> Result<T> error(String msg) {
        return error(500, msg);
    }

    /**
     * 失败响应（带状态码和消息）
     * 用法：return Result.error(401, "未登录或Token已过期");
     */
    public static <T> Result<T> error(int code, String msg) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMsg(msg);
        return result;
    }
}
