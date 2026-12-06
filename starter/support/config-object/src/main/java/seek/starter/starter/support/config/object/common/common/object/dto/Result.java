package seek.starter.starter.support.config.object.common.common.object.dto;


import seek.starter.starter.support.config.object.common.common.object.exception.ErrorCodeEnum;
import lombok.Data;

import java.util.concurrent.ConcurrentHashMap;

@Data
public class Result<T> {
    private static final ConcurrentHashMap<Integer,Result<Void>> defaultErrorResults = new ConcurrentHashMap<>();
    private int code;
    private String msg;
    private T data;
    public Result(int code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(200, "success", data);
    }
    public static <T> Result<T> success() {
        return new Result<>(200, "success",null);
    }
    public static <T> Result<T> error(int code,String msg) {
        return new Result<T>(code, msg, null);
    }
    public static Result<Void> error(ErrorCodeEnum errorCodeEnum) {
        //方便内存占用减少
        Result<Void> result=defaultErrorResults.get(errorCodeEnum.getCode());
        if (result==null){
            defaultErrorResults.put(errorCodeEnum.getCode(),new Result<>(errorCodeEnum.getCode(),errorCodeEnum.getDefaultMsg(),null));
            result=defaultErrorResults.get(errorCodeEnum.getCode());
        }return result;
    }
    public static Result<Void> error(ErrorCodeEnum errorCodeEnum,String msg) {
        return new Result<>(errorCodeEnum.getCode(),msg,null);
    }
}
