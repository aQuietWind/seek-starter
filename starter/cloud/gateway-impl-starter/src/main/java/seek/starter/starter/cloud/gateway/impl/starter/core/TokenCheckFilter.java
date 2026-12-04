package seek.starter.starter.cloud.gateway.impl.starter.core;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.core.annotation.Order;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import seek.starter.starter.cloud.gateway.impl.starter.enums.OrderEnum;
import seek.starter.starter.support.config.object.web.context.RequestContext;
import seek.starter.starter.support.config.object.web.context.RequestContextStore;
import seek.starter.starter.web.jwt.starter.core.TokenTemplate;
import seek.starter.starter.web.jwt.starter.support.JWTTemplate;

@Order(OrderEnum.ORDER_STATUS_TOKEN)
public class TokenCheckFilter implements GatewayFilter {

    private final TokenTemplate tokenTemplate;
    @Autowired
    public TokenCheckFilter(TokenTemplate tokenTemplate) {
        this.tokenTemplate = tokenTemplate;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        RequestContext requestContext = RequestContextStore.get();
        //是否跳过token检查
        if (requestContext.isAbleSkip())return chain.filter(exchange);
        //检查token
        JWTTemplate.TokenResult tokenResult=tokenTemplate.checkToken(requestContext.getToken());
        requestContext.setTokenId(String.valueOf(tokenResult.getTokenId()));
        requestContext.setRoleName(tokenResult.getRoleName());
        requestContext.setTokenVersion(tokenResult.getVersion());
        return chain.filter(exchange);
    }

}
