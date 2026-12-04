package seek.starter.starter.common.caffeine.starter.core;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import seek.starter.starter.support.config.object.common.caffeine.CaffeineData;
import seek.starter.starter.support.config.object.db.redis.RedisKeyData;
import seek.starter.starter.support.config.object.common.common.object.exception.BizException;
import seek.starter.starter.support.config.object.common.common.object.exception.ErrorCodeEnum;
import seek.starter.starter.db.redis.starter.core.RedisTemplate;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

import java.util.concurrent.TimeUnit;
import java.util.function.Function;


public class JvmCaffeineParent<T,E> {
    public static final String caffeineFail="caffeineFailResult";
    private final RedisTemplate redisTemplate;
    private final RedisKeyData redisKey;
    private final CaffeineData setting;
    private static final ObjectMapper mapper;
    private final Class<E> resultClass;
    static{
        Jackson2ObjectMapperBuilder builder=new Jackson2ObjectMapperBuilder();
        mapper = builder.build();
        // 注册Java8时间序列化模块
        mapper.registerModule(new JavaTimeModule());
    }
    // 全局单例缓存（唯一实例）
    @Getter
    protected Cache<T, E> CACHE;

    public JvmCaffeineParent(RedisTemplate redisTemplate, Class<E> resultClass, RedisKeyData redisKey, CaffeineData setting) {
        this.redisTemplate = redisTemplate;
        this.resultClass=resultClass;
        this.redisKey=redisKey;
        this.setting=setting;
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
    public void put(T key, E value) {
        CACHE.put(key, value);
    }
    //取缓存，没有返回 null
    public E getOnlyByJvm(T key) {
        return CACHE.getIfPresent(key);
    }
    // 取缓存，如果没有，自动执行 load 逻辑并写入缓存（最常用）
    public E getOnlyByJvmAndLoad(T key, Function<T, E> loader) {
        return CACHE.get(key, loader);
    }
    //删除缓存
    public void deleteOnlyByJvm(T key) {
        CACHE.invalidate(key);
    }
    //清空所有缓存
    public void clearOnlyByJvm() {
        CACHE.invalidateAll();
    }


    //jvm-redis-mysql多级缓存逻辑方法
    public E getAndAutoLoad(T key,Function<T, E> loader){
        if (key == null||key.equals("")) return null;
        return CACHE.get(key,k->getAndAutoLoadOnlyRedis(k,loader));
    }


    //jvm-redis-mysql库修改，缓存共同删除方法
    public void updateAndRemoveAllCaffeine(T key,Function<T, Boolean> loader) {
        if (key == null||key.equals("")) return;
        //执行修改或者删除操作，并且判断该操作是否成功
        if (!loader.apply(key)) throw new BizException(ErrorCodeEnum.DATA_NOT_FOUND);
        //redis清除缓存
        redisTemplate.delete(redisKey,key);
        //jvm清除缓存
        CACHE.invalidate(key);
    }

    //删除redis-jvm缓存
    public void deleteAllCaffeine(T key) {
        if (key == null||key.equals("")) return;
        //redis清除缓存
        redisTemplate.delete(redisKey,key);
        //jvm清除缓存
        CACHE.invalidate(key);
    }
    //删除redis缓存
    public void deleteRedisCaffeine(T key) {
        if (key == null||key.equals("")) return;
        //redis清除缓存
        redisTemplate.delete(redisKey,key);
    }

    public E getAndAutoLoadOnlyRedis(T key,Function<T, E> loader){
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
        E result=loader.apply(key);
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

    public E getOnlyRedis(T key){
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

    public void loadRedisCaffeine(T key,E value){
        if (key == null||key.equals("")) return;
        try {
            redisTemplate.justSetStringWithExpire(redisKey,key, mapper.writeValueAsString(value));
        } catch (JsonProcessingException e) {throw new RuntimeException(e);}
    }

    public void loadRedisAndJvmCaffeine(T key,E value){
        loadRedisCaffeine(key,value);
        CACHE.put(key,value);
    }
}
