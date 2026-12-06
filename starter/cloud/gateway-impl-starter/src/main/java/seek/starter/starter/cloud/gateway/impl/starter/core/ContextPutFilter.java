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


@Slf4j
@Order(OrderEnum.ORDER_STATUS_CONTEXT_PUT)
public class ContextPutFilter implements GlobalFilter {

    private final PropertiesConfig propertiesConfig;
    private final FilterHelperTemplate filterHelperTemplate;
    @Autowired
    public ContextPutFilter(PropertiesConfig propertiesConfig, FilterHelperTemplate filterHelperTemplate) {
        this.propertiesConfig = propertiesConfig;
        this.filterHelperTemplate = filterHelperTemplate;
    }

    //上下文放置请求头拦截
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain){
        //放置上下文
        RequestContext context=exchange.getAttribute(propertiesConfig.getRequestHeaderRequestContextName());
        if(context==null)return filterHelperTemplate.reject(exchange,"上下文为空");
        exchange=filterHelperTemplate.addAndOverwriteHeader(exchange,propertiesConfig.getRequestHeaderRequestContextName(),context);
        log.info("context:{},通过gateway过滤",context);
        //放行
        return chain.filter(exchange);
    }
}
