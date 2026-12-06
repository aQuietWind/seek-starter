package seek.starter.starter.cloud.gateway.impl.starter.core;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.annotation.Order;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import seek.starter.starter.cloud.gateway.impl.starter.config.PropertiesConfig;
import seek.starter.starter.cloud.gateway.impl.starter.enums.OrderEnum;
import seek.starter.starter.cloud.gateway.impl.starter.support.IdBlackCaffeine;
import seek.starter.starter.cloud.gateway.impl.starter.support.IpBlackCaffeine;
import seek.starter.starter.cloud.gateway.starter.core.FilterHelperTemplate;
import seek.starter.starter.common.caffeine.starter.core.JvmCaffeineParent;
import seek.starter.starter.common.common.starter.util.time.TimeUtil;
import seek.starter.starter.db.redis.starter.core.RedisIdTemplate;
import seek.starter.starter.db.redis.starter.core.RedisTemplate;
import seek.starter.starter.support.config.object.web.context.RequestContext;
import seek.starter.starter.support.config.object.web.context.RequestContextStore;

@Order(OrderEnum.ORDER_STATUS_REQUEST)
public class RequestCountFilter implements GlobalFilter {

    private final IdBlackCaffeine idBlackCaffeine;
    private final IpBlackCaffeine ipBlackCaffeine;
    private final RedisIdTemplate redisIdTemplate;
    private final RedisTemplate redisTemplate;
    private final PropertiesConfig propertiesConfig;
    private final FilterHelperTemplate filterHelperTemplate;

    @Autowired
    public RequestCountFilter(IdBlackCaffeine idBlackCaffeine, IpBlackCaffeine ipBlackCaffeine, RedisIdTemplate redisIdTemplate
            ,RedisTemplate redisTemplate, PropertiesConfig propertiesConfig, FilterHelperTemplate filterHelperTemplate) {
        this.idBlackCaffeine = idBlackCaffeine;
        this.ipBlackCaffeine = ipBlackCaffeine;
        this.redisIdTemplate = redisIdTemplate;
        this.redisTemplate = redisTemplate;
        this.propertiesConfig = propertiesConfig;
        this.filterHelperTemplate = filterHelperTemplate;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        RequestContext context = exchange.getAttribute(propertiesConfig.getRequestHeaderRequestContextName());
        if(context==null)return filterHelperTemplate.reject(exchange,"上下文为空");
        //是否跳过token检查
        if (context.isAbleSkip()) {
            if (!checkCount(ipBlackCaffeine,context.getIpAddress(),propertiesConfig.getIpBlack())){
                return filterHelperTemplate.reject(exchange,"该ip不可进");
            }
        }else {
            if (!checkCount(idBlackCaffeine,context.getTokenId(),propertiesConfig.getIdBlack())){
                return filterHelperTemplate.reject(exchange,"该id不可进");
            }
        }
        return chain.filter(exchange);
    }


    //检查流程
    private boolean checkCount(JvmCaffeineParent<String,Long> jvmCaffeine, String key, PropertiesConfig.BlackData blackData){
        //检查caffeine和redis中是否存在黑名单
        if (jvmCaffeine.getOnlyRedis(key)!=null)return false;
        //自增来访次数并检查
        long count=redisIdTemplate.IdGenerateByIncrease(blackData.getRequestCountRedisKey(),key);
        if (count>= blackData.getBlackCountEveryMinute()){
            //封禁并且设置有效期
            jvmCaffeine.loadRedisAndJvmCaffeine(key,TimeUtil.getPlusHoursStampByNow(blackData.getBlackHours()));
            //拒绝放行
            return false;
        }
        //第一次来访设置1分钟有效期
        if (count==1)redisTemplate.expire(blackData.getRequestCountRedisKey(),key);
        //同意放行
        return true;
    }


}
