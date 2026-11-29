package seek.starter.starter.web.jwt.starter.support;


import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;import seek.starter.starter.common.common.starter.core.LimitStore;
import seek.starter.starter.common.common.starter.support.Container;
import seek.starter.starter.db.redis.redisson.starter.core.RedissonTemplate;
import seek.starter.starter.db.redis.starter.core.RedisHashTemplate;
import seek.starter.starter.support.config.object.db.redis.RedisKeyData;

import java.util.Map;

@AllArgsConstructor
public abstract class SecretKeyStore {
    private final RedisHashTemplate redisHashTemplate;
    private final RedisKeyData storeKeyData;
    private final RedisKeyData storeMessageKeyData;
    private final RedissonTemplate redissonTemplate;
    private final Object id;
    private final Integer maxSize;




    public abstract boolean putOne(String value);

    public abstract boolean rebuildOne(Integer maxSize);

}
