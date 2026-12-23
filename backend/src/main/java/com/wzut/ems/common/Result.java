package com.wzut.ems.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 统一接口返回格式：{code, message, data}。
 * 所有 Controller 均返回该结构，便于前端统一处理。
 *
 * @param <T> 业务数据类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "统一接口返回结果")
public class Result<T> {

    /** 业务状态码：200 成功，400 参数错误，401 未认证，403 无权限，404 不存在，409 冲突，500 服务器错误 */
    @Schema(description = "业务状态码", example = "200")
    private Integer code;

    /** 提示信息 */
    @Schema(description = "提示信息", example = "success")
    private String message;

    /** 业务数据 */
    @Schema(description = "业务数据")
    private T data;

    /** 服务器时间，便于排查问题 */
    @Schema(description = "服务器时间")
    private LocalDateTime timestamp;

    /** 成功（无数据） */
    public static <T> Result<T> success() {
        return new Result<>(200, "success", null, LocalDateTime.now());
    }

    /** 成功（带数据） */
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "success", data, LocalDateTime.now());
    }

    /** 成功（自定义提示 + 数据） */
    public static <T> Result<T> success(String message, T data) {
        return new Result<>(200, message, data, LocalDateTime.now());
    }

    /** 失败（默认 500） */
    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null, LocalDateTime.now());
    }

    /** 失败（指定状态码） */
    public static <T> Result<T> error(Integer code, String message) {
        return new Result<>(code, message, null, LocalDateTime.now());
    }
}
