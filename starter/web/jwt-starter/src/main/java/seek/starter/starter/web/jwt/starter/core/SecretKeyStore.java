package seek.starter.starter.web.jwt.starter.core;

import jakarta.annotation.PostConstruct;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import seek.starter.starter.common.common.starter.core.LimitStore;
import seek.starter.starter.common.common.starter.support.Container;
import seek.starter.starter.db.redis.redisson.starter.core.RedissonTemplate;
import seek.starter.starter.db.redis.starter.core.RedisHashTemplate;
import seek.starter.starter.support.config.object.db.redis.RedisKeyData;
import seek.starter.starter.support.config.object.web.jwt.JWTRoleData;
import seek.starter.starter.web.jwt.starter.config.PropertiesConfig;
import seek.starter.starter.web.jwt.starter.util.SecretKeyUtil;

import javax.crypto.SecretKey;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Data
public class SecretKeyStore {

    private final ConcurrentHashMap<String, LimitStore<String>> stringKeyStores = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, ConcurrentHashMap<Integer, SecretKey>> secretKeyStores = new ConcurrentHashMap<>();
    private final PropertiesConfig propertiesConfig;
    private final RedisHashTemplate redisHashTemplate;
    private final RedissonTemplate redissonTemplate;

    @Autowired
    public SecretKeyStore(PropertiesConfig propertiesConfig, RedisHashTemplate redisHashTemplate, RedissonTemplate redissonTemplate) {
        this.propertiesConfig = propertiesConfig;
        this.redisHashTemplate = redisHashTemplate;
        this.redissonTemplate = redissonTemplate;
    }

    //初始化
    @PostConstruct
    private void init() {
        for (JWTRoleData jwtRoleData : propertiesConfig.getJwtRoles()) {
            //初始化StringKey
            stringKeyStores.put(jwtRoleData.getRoleName(), getStore(jwtRoleData.getRoleName()));
            Container<String>[] containers=stringKeyStores.get(jwtRoleData.getRoleName()).getContainers();
            //初始化密钥
            secretKeyStores.put(jwtRoleData.getRoleName(), new ConcurrentHashMap<Integer, SecretKey>());
            ConcurrentHashMap<Integer,SecretKey> map=secretKeyStores.get(jwtRoleData.getRoleName());
            //循环添加key
            for (Container<String> container : containers) {
                map.put(container.getVersion(), SecretKeyUtil.createSecretKey(container.getData()));
            }
        }
    }


    public LimitStore<String> getStore(Object id) {
        Map<Object,Object> result=redisHashTemplate.getAll(propertiesConfig.getTokenSecretKeyStore(), id);
        LimitStore<String> store=new LimitStore<>(propertiesConfig.getTokenSecretKeyStoreMax());
        //获取完整的有效集
        for(Map.Entry<Object,Object> entry:result.entrySet()){
            store.putOne(new Container<>((Integer) entry.getKey(),entry.getValue().toString()));
        }
        return store;
    }



}
