package seek.starter.starter.cloud.gateway.impl.starter.core;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.annotation.Order;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import seek.starter.starter.cloud.gateway.impl.starter.config.PropertiesConfig;
import seek.starter.starter.cloud.gateway.impl.starter.enums.OrderEnum;
import seek.starter.starter.cloud.gateway.starter.core.FilterHelperTemplate;
import seek.starter.starter.support.config.object.web.context.RequestContext;
import seek.starter.starter.support.config.object.web.context.RequestContextStore;
import seek.starter.starter.web.jwt.starter.core.TokenTemplate;
import seek.starter.starter.web.jwt.starter.support.JWTTemplate;

@Order(OrderEnum.ORDER_STATUS_TOKEN)
@Slf4j
public class TokenCheckFilter implements GlobalFilter {

    private final TokenTemplate tokenTemplate;
    private final FilterHelperTemplate filterHelperTemplate;
    private final PropertiesConfig propertiesConfig;
    @Autowired
    public TokenCheckFilter(TokenTemplate tokenTemplate, FilterHelperTemplate filterHelperTemplate,PropertiesConfig propertiesConfig) {
        this.tokenTemplate = tokenTemplate;
        this.filterHelperTemplate = filterHelperTemplate;
        this.propertiesConfig = propertiesConfig;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        RequestContext context = exchange.getAttribute(propertiesConfig.getRequestHeaderRequestContextName());
        if(context==null)return filterHelperTemplate.reject(exchange,"上下文为空");
        //是否跳过token检查
        if (context.isAbleSkip())return chain.filter(exchange);
        //检查token
        JWTTemplate.TokenResult tokenResult;
        try {
            tokenResult=tokenTemplate.checkToken(context.getToken());
        }catch (Exception e){
            System.err.println(e);
            return filterHelperTemplate.reject(exchange,"令牌身份校验失败");
        }
        context.setTokenId(String.valueOf(tokenResult.getTokenId()));
        context.setRoleName(tokenResult.getRoleName());
        context.setTokenVersion(tokenResult.getVersion());
        return chain.filter(exchange);
    }

}
