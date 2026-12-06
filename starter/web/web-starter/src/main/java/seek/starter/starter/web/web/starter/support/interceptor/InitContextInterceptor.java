package seek.starter.starter.web.web.starter.support.interceptor;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.web.servlet.HandlerInterceptor;
import seek.starter.starter.db.redis.starter.core.RedisIdTemplate;
import seek.starter.starter.support.config.object.web.context.RequestContext;
import seek.starter.starter.support.config.object.web.context.RequestContextStore;
import seek.starter.starter.web.web.starter.config.PropertiesConfig;
import seek.starter.starter.web.web.starter.enums.OrderEnum;

import java.util.Objects;

@Slf4j
@Order(OrderEnum.ORDER_STATUS_INIT)
public class InitContextInterceptor implements HandlerInterceptor {

    private final PropertiesConfig propertiesConfig;
    private final RedisIdTemplate redisIdTemplate;
    @Autowired
    public InitContextInterceptor(PropertiesConfig propertiesConfig, RedisIdTemplate redisIdTemplate) {
        this.propertiesConfig = propertiesConfig;
        this.redisIdTemplate = redisIdTemplate;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object Handle)throws Exception{
        //初始化上下文
        Cookie[] cookieList=request.getCookies();
        RequestContextStore.set(new RequestContext(
                ""+redisIdTemplate.IdGenerateByIncrease(propertiesConfig.getTraceIdRedisKey())
                ,request.getRequestURI()
                ,Objects.requireNonNull(request.getRemoteAddr())
                ,cookieList==null?null:cookieList[0].getValue()));
        return true;
    }

    @Override
    public void afterCompletion(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handle, Exception ex)throws Exception{
        log.info("context:{} ,离开服务",RequestContextStore.get());
        RequestContextStore.remove();
    }
}
