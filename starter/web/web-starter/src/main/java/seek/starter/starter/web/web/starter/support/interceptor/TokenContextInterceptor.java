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
import seek.starter.starter.web.jwt.starter.core.TokenTemplate;
import seek.starter.starter.web.jwt.starter.support.JWTTemplate;
import seek.starter.starter.web.web.starter.enums.OrderEnum;
import seek.starter.starter.web.web.starter.util.WebInterceptorUtil;

@Slf4j
@Order(OrderEnum.ORDER_STATUS_TOKEN)
public class TokenContextInterceptor implements HandlerInterceptor {


    private final TokenTemplate tokenTemplate;
    @Autowired
    public TokenContextInterceptor(TokenTemplate tokenTemplate) {
        this.tokenTemplate = tokenTemplate;
    }

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object Handle)throws Exception{
        RequestContext requestContext = RequestContextStore.get();
        //是否跳过token检查
        if (requestContext.isAbleSkip())return true;
        //检查token
        JWTTemplate.TokenResult tokenResult;
        try {
            tokenResult=tokenTemplate.checkToken(requestContext.getToken());
        }catch (Exception e){
            log.warn("ip:{} ,失败校验token",requestContext.getIpAddress());
            return WebInterceptorUtil.respondErrorResult(response, ErrorCodeEnum.UNAUTHORIZED,"错误token");
        }
        requestContext.setTokenId(String.valueOf(tokenResult.getTokenId()));
        requestContext.setRoleName(tokenResult.getRoleName());
        requestContext.setTokenVersion(tokenResult.getVersion());
        return true;
    }

    @Override
    public void afterCompletion(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handle, Exception ex)throws Exception{}
}
