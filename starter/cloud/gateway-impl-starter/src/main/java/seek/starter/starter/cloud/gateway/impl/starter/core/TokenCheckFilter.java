package seek.starter.starter.cloud.gateway.impl.starter.core;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.annotation.Order;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import seek.starter.starter.cloud.gateway.impl.starter.enums.OrderEnum;
import seek.starter.starter.cloud.gateway.starter.core.FilterHelperTemplate;
import seek.starter.starter.support.config.object.web.context.RequestContext;
import seek.starter.starter.support.config.object.web.context.RequestContextStore;
import seek.starter.starter.web.jwt.starter.core.TokenTemplate;
import seek.starter.starter.web.jwt.starter.support.JWTTemplate;

@Order(OrderEnum.ORDER_STATUS_TOKEN)
public class TokenCheckFilter implements GlobalFilter {

    private final TokenTemplate tokenTemplate;
    private final FilterHelperTemplate filterHelperTemplate;
    @Autowired
    public TokenCheckFilter(TokenTemplate tokenTemplate, FilterHelperTemplate filterHelperTemplate) {
        this.tokenTemplate = tokenTemplate;
        this.filterHelperTemplate = filterHelperTemplate;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        RequestContext requestContext = RequestContextStore.get();
        System.err.println("token check filter");
        //是否跳过token检查
        if (requestContext.isAbleSkip())return chain.filter(exchange);
        //检查token
        JWTTemplate.TokenResult tokenResult;
        try {
            tokenResult=tokenTemplate.checkToken(requestContext.getToken());
        }catch (Exception e){
            return filterHelperTemplate.reject(exchange,"令牌身份校验失败");
        }
        requestContext.setTokenId(String.valueOf(tokenResult.getTokenId()));
        requestContext.setRoleName(tokenResult.getRoleName());
        requestContext.setTokenVersion(tokenResult.getVersion());
        return chain.filter(exchange);
    }

}
