package seek.starter.starter.db.redis.starter.core;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import seek.starter.starter.support.config.object.db.redis.RedisKeyData;

public class RedisZsetTemplate {

    private final StringRedisTemplate stringRedisTemplate;
    @Autowired
    public RedisZsetTemplate(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }
    public Object getByScore(RedisKeyData redisKeyData,Object id, String score) {
        return stringRedisTemplate.opsForZSet().score(redisKeyData.getRedisKey(id),score);
    }
}
