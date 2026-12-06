package seek.starter.starter.cloud.cloud.web.starter.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import seek.starter.starter.support.config.object.common.common.object.dto.Result;
import seek.starter.starter.support.config.object.common.common.object.exception.ErrorCodeEnum;

import java.io.IOException;

public class WebInterceptorUtil {
    private final static ObjectMapper objectMapper = new ObjectMapper();

    public static boolean respondErrorResult(HttpServletResponse response, ErrorCodeEnum errorCodeEnum,String msg) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(errorCodeEnum.getHttpStatus().value());
        response.getWriter().write(objectMapper.writeValueAsString(Result.error(errorCodeEnum,msg)));
        response.getWriter().flush();
        return false;
    }
    public static boolean respondErrorResult(HttpServletResponse response, ErrorCodeEnum errorCodeEnum) throws IOException {
        return respondErrorResult(response,errorCodeEnum,null);
    }

    public static boolean defaultRespondErrorResult(HttpServletResponse response) throws IOException {
        return respondErrorResult(response,ErrorCodeEnum.UNAUTHORIZED,"非法方式请求服务");
    }
}
