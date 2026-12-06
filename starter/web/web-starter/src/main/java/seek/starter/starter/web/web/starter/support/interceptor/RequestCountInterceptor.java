package seek.starter.starter.web.web.starter.support.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.web.servlet.HandlerInterceptor;
import seek.starter.starter.common.caffeine.starter.core.JvmCaffeineParent;
import seek.starter.starter.common.common.starter.util.time.TimeUtil;
import seek.starter.starter.db.redis.starter.core.RedisIdTemplate;
import seek.starter.starter.db.redis.starter.core.RedisTemplate;
import seek.starter.starter.support.config.object.common.common.object.exception.ErrorCodeEnum;
import seek.starter.starter.support.config.object.common.context.TokenIdContext;
import seek.starter.starter.support.config.object.web.context.RequestContext;
import seek.starter.starter.support.config.object.web.context.RequestContextStore;
import seek.starter.starter.web.web.starter.config.PropertiesConfig;
import seek.starter.starter.web.web.starter.enums.OrderEnum;
import seek.starter.starter.web.web.starter.support.caffeine.IdBlackCaffeine;
import seek.starter.starter.web.web.starter.support.caffeine.IpBlackCaffeine;
import seek.starter.starter.web.web.starter.util.WebInterceptorUtil;

@Order(OrderEnum.ORDER_STATUS_REQUEST)
public class RequestCountInterceptor implements HandlerInterceptor {

    private final IdBlackCaffeine idBlackCaffeine;
    private final IpBlackCaffeine ipBlackCaffeine;
    private final RedisIdTemplate redisIdTemplate;
    private final RedisTemplate redisTemplate;
    private final PropertiesConfig propertiesConfig;

    @Autowired
    public RequestCountInterceptor(IdBlackCaffeine idBlackCaffeine, IpBlackCaffeine ipBlackCaffeine, RedisIdTemplate redisIdTemplate
            , RedisTemplate redisTemplate, PropertiesConfig propertiesConfig) {
        this.idBlackCaffeine = idBlackCaffeine;
        this.ipBlackCaffeine = ipBlackCaffeine;
        this.redisIdTemplate = redisIdTemplate;
        this.redisTemplate = redisTemplate;
        this.propertiesConfig = propertiesConfig;
    }

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object Handle)throws Exception{
        RequestContext requestContext = RequestContextStore.get();
        //是否跳过token检查
        if (requestContext.isAbleSkip()) {
            if (!checkCount(ipBlackCaffeine, requestContext.getIpAddress(), propertiesConfig.getIpBlack())){
                return WebInterceptorUtil.respondErrorResult(response, ErrorCodeEnum.ACCOUNT_FORBIDDEN,"ip已经被封禁");
            }else return true;
        }else {
            if (!checkCount(idBlackCaffeine, requestContext.getTokenId(), propertiesConfig.getIdBlack())){
                return WebInterceptorUtil.respondErrorResult(response, ErrorCodeEnum.ACCOUNT_FORBIDDEN,"id已经被封禁");
            }else return true;
        }
    }

    @Override
    public void afterCompletion(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handle, Exception ex)throws Exception{
        TokenIdContext.remove();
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
