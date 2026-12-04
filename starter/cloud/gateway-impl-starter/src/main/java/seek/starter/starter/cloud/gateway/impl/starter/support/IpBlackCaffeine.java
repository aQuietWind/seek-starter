package seek.starter.starter.cloud.gateway.impl.starter.support;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import seek.starter.starter.cloud.gateway.impl.starter.config.PropertiesConfig;
import seek.starter.starter.common.caffeine.starter.core.JvmCaffeineParent;
import seek.starter.starter.db.redis.starter.core.RedisTemplate;

@Component
public class IpBlackCaffeine extends JvmCaffeineParent<String,Long> {
    @Autowired
    public IpBlackCaffeine(RedisTemplate redisTemplate, PropertiesConfig propertiesConfig) {
        super(redisTemplate,Long.class, propertiesConfig.getIpBlack().getBlackCaffeineRedisKeyData()
                ,propertiesConfig.getIpBlack().getCaffeineSetting());
    }
}
