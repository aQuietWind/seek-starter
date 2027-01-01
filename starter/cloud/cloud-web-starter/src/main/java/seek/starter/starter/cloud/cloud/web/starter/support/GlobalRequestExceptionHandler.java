package seek.starter.starter.cloud.cloud.web.starter.support;

import org.springframework.web.bind.MissingServletRequestParameterException;
import seek.starter.starter.support.config.object.common.common.object.dto.Result;
import seek.starter.starter.support.config.object.common.common.object.exception.BizException;
import seek.starter.starter.support.config.object.common.common.object.exception.ErrorCodeEnum;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.yaml.snakeyaml.constructor.DuplicateKeyException;

import static org.springframework.core.NestedExceptionUtils.getRootCause;

@RestControllerAdvice
@Slf4j
public class GlobalRequestExceptionHandler {

    private Result<?> quickResponse(ErrorCodeEnum errorCodeEnum, HttpServletResponse response) {
        response.setStatus(errorCodeEnum.getHttpStatus().value());
        return Result.error(errorCodeEnum);
    }
    private Result<?> quickResponse(ErrorCodeEnum errorCodeEnum, HttpServletResponse response,Exception e) {
        response.setStatus(errorCodeEnum.getHttpStatus().value());
        return Result.error(errorCodeEnum,e.getMessage());
    }
    private Result<?> quickResponseAndLog(ErrorCodeEnum errorCodeEnum, HttpServletResponse response,Exception e) {
        log.warn(e.getMessage());
        return quickResponse(errorCodeEnum,response);
    }

    // 捕获自定义业务异常（最高优先级）
    @ExceptionHandler(BizException.class)
    public Result<?> handleBizException(BizException e, HttpServletResponse response) {
        ErrorCodeEnum codeEnum = e.getErrorCode();
        return quickResponse(codeEnum, response,e);
    }

    // 参数校验异常
    @ExceptionHandler({MissingServletRequestParameterException.class,IllegalArgumentException.class,IllegalStateException.class, MethodArgumentTypeMismatchException.class})
    public Result<?> handleParamError(Exception e, HttpServletResponse response) {
        return quickResponseAndLog(ErrorCodeEnum.PARAM_ERROR, response,e);
    }

    //路径不合法异常
    @ExceptionHandler(NoResourceFoundException.class)
    public Result<?> handlePathException(Exception e, HttpServletResponse response) {
        return quickResponseAndLog(ErrorCodeEnum.BAD_REQUEST_PATH,response,e);
    }

    //数据插入冲突异常
    @ExceptionHandler(DuplicateKeyException.class)
    public Result<?> handleUniqueKeyError(DuplicateKeyException e, HttpServletResponse response) {
        return quickResponseAndLog(ErrorCodeEnum.DATA_SURVIVE,response,e);
    }

    //方法模式不合法异常
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public Result<?> handleMethodException(Exception e, HttpServletResponse response) {
        return quickResponseAndLog(ErrorCodeEnum.METHOD_NOT_ALLOW,response,e);
    }

    // 系统异常
    @ExceptionHandler(RuntimeException.class)
    public Result<?> handleRuntimeError(Exception e, HttpServletResponse response){
        // 打印完整堆栈日志，用于线上排查
        log.error("服务发生运行时系统异常",e);
        return quickResponse(ErrorCodeEnum.SERVER_ERROR,response);
    }
    // 系统未知兜底异常（500）
    @ExceptionHandler(Exception.class)
    public Result<?> handleServerError(Exception e, HttpServletResponse response) {
        // 打印完整堆栈日志，用于线上排查
        log.error("服务发生未知系统异常",e);
        return quickResponse(ErrorCodeEnum.SERVER_ERROR,response);
    }






}