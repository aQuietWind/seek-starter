package seek.starter.starter.support.config.object.common.caffeine;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import seek.starter.starter.support.config.object.db.redis.RedisKeyData;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RedisJvmCaffeineData {
    private RedisKeyData redisKey;
    private CaffeineData jvmSetting;
}
