package seek.starter.starter.common.caffeine.starter.core;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import seek.starter.starter.db.redis.starter.core.RedisTemplate;
import seek.starter.starter.support.config.object.db.redis.RedisKeyData;

import java.util.function.Function;

public class RedisCaffeine<K, V> {
    public static final String caffeineFail="caffeineFailResult";
    private final RedisTemplate redisTemplate;
    private final RedisKeyData redisKey;
    private final ObjectMapper mapper;

    private final Class<V> resultClass;
    public RedisCaffeine(RedisTemplate redisTemplate, RedisKeyData redisKey, Class<V> resultClass,ObjectMapper mapper) {
        this.redisTemplate = redisTemplate;
        this.redisKey = redisKey;
        this.resultClass = resultClass;
        this.mapper=mapper;
    }

    public V getAndAutoLoadOnlyRedis(K key, Function<K, V> loader){
        if (key == null||key.equals("")) return null;
        //从redis中获取分布式缓存
        String json= redisTemplate.getString(redisKey,key);
        //判断是否为空
        if (json!=null&& !json.isEmpty()){
            //判断是否为缓存穿透
            if (caffeineFail.equals(json))return null;
            //返回正确值
            try {
                return mapper.readValue(json,resultClass);
            } catch (JsonProcessingException e) {throw new RuntimeException(e);}
        }
        //从目标方法中获取值
        V result=loader.apply(key);
        //防止缓存穿透,在分布式场景下预先写入redis中，除此，可用额外缓存空值代替方案进行jvm处直接判断是否为缓存
        if (result==null){
            //切记不要误用set(String,String,long),这个会导致数据偏移，会造成实际字符串的不同,而且它和set(String,String,Duration)很像，也很容易误写
            redisTemplate.trySetStringWithExpire(redisKey,key, caffeineFail);
            return null;
        }
        //不是缓存穿透则存储到redis做分布式缓存后返回
        try {
            redisTemplate.justSetStringWithExpire(redisKey,key, mapper.writeValueAsString(result));
        } catch (JsonProcessingException e) {throw new RuntimeException(e);}
        return result;
    }


    public V getOnlyRedis(K key){
        if (key == null||key.equals("")) return null;
        //从redis中获取分布式缓存
        String json= redisTemplate.getString(redisKey,key);
        //判断是否为空
        if (json!=null&& !json.isEmpty()){
            //判断是否为缓存穿透
            if (caffeineFail.equals(json))return null;
            //返回正确值
            try {
                return mapper.readValue(json,resultClass);
            } catch (JsonProcessingException e) {throw new RuntimeException(e);}
        }
        return null;
    }

    public void loadRedisCaffeine(K key, V value){
        if (key == null||key.equals("")) return;
        try {
            redisTemplate.justSetStringWithExpire(redisKey,key, mapper.writeValueAsString(value));
        } catch (JsonProcessingException e) {throw new RuntimeException(e);}
    }


    //删除redis缓存
    public void deleteRedisCaffeine(K key) {
        if (key == null||key.equals("")) return;
        //redis清除缓存
        redisTemplate.delete(redisKey,key);
    }
}
