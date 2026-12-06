package seek.starter.starter.db.redis.starter.core;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import seek.starter.starter.support.config.object.db.redis.RedisKeyData;

import java.util.List;
import java.util.Map;

public class RedisHashTemplate {
    private final StringRedisTemplate stringRedisTemplate;
    @Autowired
    public RedisHashTemplate(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    public String getOneColumn(RedisKeyData redisKeyData,Object id,String columnName) {
        Object result=stringRedisTemplate.opsForHash().get(redisKeyData.getRedisKey(id), columnName);
        return result==null?null:result.toString();
    }

    public List<Object> getColumn(RedisKeyData redisKeyData, Object id, String ... columnName) {
        return stringRedisTemplate.opsForHash().multiGet(redisKeyData.getRedisKey(id), List.of(columnName));
    }

    public Map<Object, Object> getAll(RedisKeyData redisKeyData, Object id) {
        return stringRedisTemplate.opsForHash().entries(redisKeyData.getRedisKey(id));
    }

    public void deleteColumn(RedisKeyData redisKeyData, Object id,String ... columnName) {
        stringRedisTemplate.opsForHash().delete(redisKeyData.getRedisKey(id),(Object[]) columnName);
    }
    public void deleteColumn(RedisKeyData redisKeyData, Object id,Object ... columnName) {
        for (int i = 0; i < columnName.length; i++) {
            columnName[i] = columnName[i].toString();
        }
        stringRedisTemplate.opsForHash().delete(redisKeyData.getRedisKey(id),columnName);
    }

    public void setOneColumn(RedisKeyData redisKeyData, Object id,String columnName,Object value) {
        stringRedisTemplate.opsForHash().put(redisKeyData.getRedisKey(id),columnName,value);
    }
    public void setOneColumn(RedisKeyData redisKeyData, Object id,Object columnName,Object value) {
        setOneColumn(redisKeyData,id,columnName.toString(),value);
    }

    public void setColumn(RedisKeyData redisKeyData, Object id,Map<String,String> map) {
        stringRedisTemplate.opsForHash().putAll(redisKeyData.getRedisKey(id),map);
    }
}
