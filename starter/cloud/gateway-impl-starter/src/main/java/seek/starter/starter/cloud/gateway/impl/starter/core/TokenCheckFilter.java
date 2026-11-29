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
import seek.starter.starter.web.jwt.starter.core.JWTTemplate;

import java.util.List;

@Order(OrderEnum.ORDER_STATUS_TOKEN)
public class TokenCheckFilter implements GatewayFilter {

    private final JWTTemplate jwtTemplate;
    @Autowired
    public TokenCheckFilter(JWTTemplate jwtTemplate) {
        this.jwtTemplate = jwtTemplate;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        RequestContext requestContext = RequestContextStore.get();
        return chain.filter(exchange);
    }



    //检验token是否有效
//    private long checkToken(String token){
//        //检测token是否为空
//        if(token == null||token.isEmpty())return JWTUtil.FailResult;
//        TokenCheckResult result;
//        //检查token是否有效
//        try {result= JWTUtil.jwtCheckByList(token, jwtConfig.getHeaderSeparator(),jwtHeaders);}
//        catch (Exception e){
//            logger.warn("token:{},解码失败",token);
//            return JWTUtil.FailResult;
//        }
//        if (result.getResultId()==JWTUtil.FailResult)return JWTUtil.FailResult;
//        //检验redis是否存在该token
//        if(stringRedisTemplate.opsForZSet().score(commonRedisKeyConfig.getLoginToken().getRedisKey(result.getResultId()), result.getToken())==null) return JWTUtil.FailResult;
//        return result.getResultId();
//    }
}
