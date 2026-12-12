package seek.starter.starter.mq.rabbitmq.error.system.starter.support;

import org.springframework.beans.factory.annotation.Autowired;
import seek.starter.starter.common.caffeine.starter.core.JvmCaffeineParent;
import seek.starter.starter.db.redis.starter.core.RedisTemplate;
import seek.starter.starter.mq.rabbitmq.error.system.starter.configuration.PropertiesConfig;
import seek.starter.starter.mq.rabbitmq.error.system.starter.support.entity.ErrorHandleRule;

public class ErrorHandleRuleCaffeine extends JvmCaffeineParent<String,ErrorHandleRule> {
    @Autowired
    public ErrorHandleRuleCaffeine(RedisTemplate redisTemplate, PropertiesConfig propertiesConfig) {
        super(redisTemplate, ErrorHandleRule.class,propertiesConfig.getRuleCaffeineRedisKey(),propertiesConfig.getRuleCaffeine());
    }
}
