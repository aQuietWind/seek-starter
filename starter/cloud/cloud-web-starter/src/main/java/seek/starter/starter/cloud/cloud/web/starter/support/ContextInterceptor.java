package seek.starter.starter.cloud.cloud.web.starter.support;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.servlet.HandlerInterceptor;
import seek.starter.starter.cloud.cloud.web.starter.config.PropertiesConfig;
import seek.starter.starter.cloud.cloud.web.starter.util.WebInterceptorUtil;
import seek.starter.starter.support.config.object.common.common.object.dto.Result;
import seek.starter.starter.support.config.object.common.common.object.exception.BizException;
import seek.starter.starter.support.config.object.common.common.object.exception.ErrorCodeEnum;
import seek.starter.starter.support.config.object.web.context.RequestContext;
import seek.starter.starter.support.config.object.web.context.RequestContextStore;

@Slf4j
public class ContextInterceptor implements HandlerInterceptor {

    private final static ObjectMapper objectMapper = new ObjectMapper();

    private final PropertiesConfig propertiesConfig;
    @Autowired
    public ContextInterceptor(PropertiesConfig propertiesConfig) {
        this.propertiesConfig = propertiesConfig;
    }
    @Override
    public boolean preHandle(HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object Handle)throws Exception{
        // 获取Context上下文
        String contextJson=request.getHeader(propertiesConfig.getRequestHeaderRequestContextName());
        RequestContext context;
        if (contextJson==null) {
            log.warn("空context尝试进入该服务");
            return WebInterceptorUtil.defaultRespondErrorResult(response);
        }
        context=objectMapper.readValue(contextJson,RequestContext.class);
        //放入context上下文
        RequestContextStore.set(context);
        boolean ableInto=context.isAbleSkip()||context.getTokenId() != null;
        if (ableInto) {
            log.info("context:{} ,进入该服务", context);
            return true;
        }else {
            log.warn("非法context:{},试图以非法方式进入服务",context);
            return WebInterceptorUtil.defaultRespondErrorResult(response);
        }
    }

    @Override
    public void afterCompletion(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handle, Exception ex)throws Exception{
        log.info("context:{} ,离开该服务",RequestContextStore.get());
        RequestContextStore.remove();
    }


}
