package seek.starter.starter.web.web.starter.support.caffeine;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import seek.starter.starter.common.caffeine.starter.core.JvmCaffeineParent;
import seek.starter.starter.db.redis.starter.core.RedisTemplate;
import seek.starter.starter.web.web.starter.config.PropertiesConfig;

@Component
public class IdBlackCaffeine extends JvmCaffeineParent<String,Long> {
    @Autowired
    public IdBlackCaffeine(RedisTemplate redisTemplate, PropertiesConfig propertiesConfig) {
        super(redisTemplate,Long.class, propertiesConfig.getIdBlack().getBlackCaffeineRedisKey()
                , propertiesConfig.getIdBlack().getCaffeineSetting());
    }
}
