package seek.starter.starter.web.web.starter.support.interceptor;


import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.web.servlet.HandlerInterceptor;
import seek.starter.starter.support.config.object.common.common.object.exception.ErrorCodeEnum;
import seek.starter.starter.support.config.object.web.context.RequestContext;
import seek.starter.starter.support.config.object.web.context.RequestContextStore;
import seek.starter.starter.web.web.starter.config.PropertiesConfig;
import seek.starter.starter.web.web.starter.enums.OrderEnum;
import seek.starter.starter.web.web.starter.util.WebInterceptorUtil;

@Order(OrderEnum.ORDER_STATUS_PATH)
@Slf4j
public class PathCheckInterceptor implements HandlerInterceptor {
    private final PropertiesConfig propertiesConfig;
    @Autowired
    public PathCheckInterceptor(PropertiesConfig propertiesConfig ) {
        this.propertiesConfig=propertiesConfig;
    }

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object Handle)throws Exception{
        RequestContext context= RequestContextStore.get();
        //检查是否需要跳过检查
        context.setAbleSkip(propertiesConfig.checkAllowPath(context.getRequestPath()));
        if (!propertiesConfig.checkRejectPath(context.getRequestPath())) {
            return WebInterceptorUtil.respondErrorResult(response, ErrorCodeEnum.BAD_REQUEST_PATH,"该路径无法进入");
        }
        return true;
    }

    @Override
    public void afterCompletion(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handle, Exception ex)throws Exception{}
}
