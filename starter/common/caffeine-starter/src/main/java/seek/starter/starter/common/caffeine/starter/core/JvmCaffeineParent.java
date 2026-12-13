package seek.starter.starter.common.caffeine.starter.core;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.Getter;
import seek.starter.starter.support.config.object.common.caffeine.CaffeineData;
import seek.starter.starter.support.config.object.common.caffeine.RedisJvmCaffeineData;
import seek.starter.starter.support.config.object.db.redis.RedisKeyData;
import seek.starter.starter.support.config.object.common.common.object.exception.BizException;
import seek.starter.starter.support.config.object.common.common.object.exception.ErrorCodeEnum;
import seek.starter.starter.db.redis.starter.core.RedisTemplate;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

import java.util.concurrent.TimeUnit;
import java.util.function.Function;


public class JvmCaffeineParent<K, V> {
    private final RedisCaffeine<K,V> redisCaffeine;
    private final CaffeineData setting;
    private static final ObjectMapper mapper;
    static{
        Jackson2ObjectMapperBuilder builder=new Jackson2ObjectMapperBuilder();
        mapper = builder.build();
        // 注册Java8时间序列化模块
        mapper.registerModule(new JavaTimeModule());
    }
    // 全局单例缓存（唯一实例）
    @Getter
    protected Cache<K, V> CACHE;

    public JvmCaffeineParent(RedisTemplate redisTemplate, Class<V> resultClass, RedisKeyData redisKey, CaffeineData setting) {
        this.setting = setting;
        redisCaffeine=new RedisCaffeine<>(redisTemplate,redisKey,resultClass,mapper);
        defaultInit();
    }
    public JvmCaffeineParent(RedisTemplate redisTemplate, Class<V> resultClass, RedisJvmCaffeineData setting) {
        this.setting = setting.getJvmSetting();
        redisCaffeine=new RedisCaffeine<>(redisTemplate,setting.getRedisKey(),resultClass,mapper);
        defaultInit();
    }

    protected void defaultInit(){
        this.CACHE=Caffeine.newBuilder()
                .maximumSize(setting.getMaxSize())
                .expireAfterWrite(setting.getExpireSeconds(), TimeUnit.SECONDS)
                .recordStats()
                .build();
    }

    protected void defaultDestroy(){
        CACHE.cleanUp();
        CACHE.invalidateAll();
    }

    // 存缓存
    public void putJvm(K key, V value) {
        CACHE.put(key, value);
    }
    //取缓存，没有返回 null
    public V getOnlyByJvm(K key) {
        return CACHE.getIfPresent(key);
    }
    // 取缓存，如果没有，自动执行 load 逻辑并写入缓存（最常用）
    public V getOnlyByJvmAndLoad(K key, Function<K, V> loader) {
        return CACHE.get(key, loader);
    }
    //删除缓存
    public void deleteOnlyByJvm(K key) {
        CACHE.invalidate(key);
    }
    //清空所有缓存
    public void clearOnlyByJvm() {
        CACHE.invalidateAll();
    }


    //jvm-redis-mysql多级缓存逻辑方法
    public V getAndAutoLoadAllCaffeine(K key, Function<K, V> loader){
        return CACHE.get(key,k->getAndAutoLoadOnlyRedis(k,loader));
    }


    //jvm-redis-mysql库修改，缓存共同删除方法
    public void updateAndRemoveAllCaffeine(K key, Function<K, Boolean> loader) {
        //执行修改或者删除操作，并且判断该操作是否成功
        if (!loader.apply(key)) throw new BizException(ErrorCodeEnum.DATA_NOT_FOUND);
        deleteAllCaffeine(key);
    }

    //删除redis-jvm缓存
    public void deleteAllCaffeine(K key) {
        //redis清除缓存
        deleteRedisCaffeine(key);
        //jvm清除缓存
        CACHE.invalidate(key);
    }

    //删除redis缓存
    public void deleteRedisCaffeine(K key) {
        redisCaffeine.deleteRedisCaffeine(key);
    }

    public V getAndAutoLoadOnlyRedis(K key, Function<K, V> loader){
        return redisCaffeine.getAndAutoLoadOnlyRedis(key,loader);
    }

    public V getOnlyRedis(K key){
        return redisCaffeine.getOnlyRedis(key);
    }

    public void loadRedisCaffeine(K key, V value){
        redisCaffeine.loadRedisCaffeine(key,value);
    }

    public void loadRedisAndJvmCaffeine(K key, V value){
        loadRedisCaffeine(key,value);
        CACHE.put(key,value);
    }
}
