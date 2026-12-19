package com.branch.exception.handle;

import com.branch.exception.BaseException;
import com.branch.exception.ErrorCode;
import com.branch.response.Result;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
@Order(100)
@Slf4j
public class GlobalExceptionHandler {

    /**
     * 处理自定义业务异常 BaseException
     * 返回状态码 + Result.error
     */
    @ExceptionHandler(BaseException.class)
    public Result exception(BaseException e) {
        return Result.error(ErrorCode.COMMON_ERROR,e.getMessage() + ">>>>去联系管理员");
    }

    /**
     * @param e
     * @return
     */
    @ExceptionHandler(Exception.class)
    public Result handleException(Exception e) {
        log.error("未知异常: {}", e.getMessage(), e);
        return Result.error(ErrorCode.UNKOWN_ERROR,"服务器开小差了,请稍后再试");
    }
}

