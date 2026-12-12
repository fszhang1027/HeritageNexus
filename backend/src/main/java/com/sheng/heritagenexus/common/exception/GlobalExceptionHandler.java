package com.sheng.heritagenexus.common.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.sheng.heritagenexus.common.Result;
import org.springframework.validation.FieldError;
import org.springframework.validation.BindException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.stream.Collectors;

@ControllerAdvice("com.sheng.heritagenexus.controller")
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BindException.class)
    @ResponseBody
    public Result<Object> handleValidation(BindException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        return Result.error(400, msg);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    @ResponseBody
    public Result<Object> handleMalformedInput() {
        return Result.error(400, "参数格式错误，日期时间请使用 yyyy-MM-dd HH:mm:ss");
    }

    @ExceptionHandler(DuplicateKeyException.class)
    @ResponseBody
    public Result<Object> handleDuplicate() {
        return Result.error(409, "记录已存在，请勿重复提交");
    }

    @ExceptionHandler(CustomException.class)
    @ResponseBody
    public Result<Object> handleCustom(CustomException e) {
        return Result.error(e.getCode(), e.getMsg());
    }

    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    @ResponseBody
    @org.springframework.web.bind.annotation.ResponseStatus(org.springframework.http.HttpStatus.FORBIDDEN)
    public Result<Object> handleForbidden() {
        return Result.error(403, "无权执行此操作");
    }

    @ExceptionHandler(Exception.class)
    @ResponseBody
    public Result<Object> handleException(Exception e) {
        log.error("系统异常:", e);
        return Result.error();
    }

}