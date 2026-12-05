package seek.starter.starter.cloud.gateway.impl.starter.core;

import org.apache.skywalking.apm.toolkit.trace.TraceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpCookie;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.util.MultiValueMap;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import seek.starter.starter.cloud.gateway.impl.starter.config.PropertiesConfig;
import seek.starter.starter.cloud.gateway.impl.starter.enums.OrderEnum;
import seek.starter.starter.cloud.gateway.starter.core.FilterHelperTemplate;
import seek.starter.starter.db.redis.starter.core.RedisIdTemplate;
import seek.starter.starter.support.config.object.web.context.RequestContext;
import seek.starter.starter.support.config.object.web.context.RequestContextStore;

import java.util.Objects;

@Order(OrderEnum.ORDER_STATUS_INIT)
public class InitContextFilter implements GlobalFilter {

    private final FilterHelperTemplate filterHelperTemplate;
    private final PropertiesConfig propertiesConfig;
    private final RedisIdTemplate redisIdTemplate;
    @Autowired
    public InitContextFilter(FilterHelperTemplate filterHelperTemplate, PropertiesConfig propertiesConfig
    , RedisIdTemplate redisIdTemplate) {
        this.filterHelperTemplate = filterHelperTemplate;
        this.propertiesConfig = propertiesConfig;
        this.redisIdTemplate = redisIdTemplate;
    }

    //上下文初始化拦截
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain){
        ServerHttpRequest request = exchange.getRequest();
        //初始化上下文
        RequestContextStore.set(new RequestContext(
                TraceContext.traceId()
//                ""+redisIdTemplate.IdGenerateByIncrease(propertiesConfig.getTraceId())
                ,request.getURI().getPath()
                ,Objects.requireNonNull(request.getRemoteAddress()).getAddress().getHostAddress()
                ,request.getCookies().get(propertiesConfig.getRequestHeaderTokenName()).getFirst().getValue()));
        //放行
        System.err.println(RequestContextStore.get());
        return chain.filter(exchange);
    }
}
