package seek.starter.starter.web.jwt.starter.support;

import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import seek.starter.starter.common.common.starter.core.LimitStore;
import seek.starter.starter.common.common.starter.support.Container;
import seek.starter.starter.db.redis.redisson.starter.core.RedissonTemplate;
import seek.starter.starter.db.redis.starter.core.RedisHashTemplate;
import seek.starter.starter.support.config.object.common.common.object.exception.BizException;
import seek.starter.starter.support.config.object.common.common.object.exception.ErrorCodeEnum;
import seek.starter.starter.support.config.object.web.jwt.JWTRoleData;
import seek.starter.starter.web.jwt.starter.config.PropertiesConfig;
import seek.starter.starter.web.jwt.starter.enums.RedisSecretKeyStoreEnum;
import seek.starter.starter.web.jwt.starter.util.SecretKeyUtil;

import javax.crypto.SecretKey;
import java.security.SecureRandom;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Data
public class SecretKeyStore {
    // 字符集：大小写+数字，62+14+2+10=88个字符
    private static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()_+-=`~,.<>/?[]{}";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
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
            //初始化StringSecretKey
            stringKeyStores.put(jwtRoleData.getRoleName(), initStore(jwtRoleData.getRoleName()));
            //初始化密钥Map对象
            secretKeyStores.put(jwtRoleData.getRoleName(), new ConcurrentHashMap<Integer, SecretKey>());
            //循环添加Map
            for (Container<String> container : stringKeyStores.get(jwtRoleData.getRoleName()).getContainers()) {
                if (container==null)continue;
                System.err.println(container);
                System.err.println(2332323);
                secretKeyStores.get(jwtRoleData.getRoleName()).put(container.getVersion(), SecretKeyUtil.createSecretKey(container.getData()));
            }
            System.err.println("323132142342434324");
            System.err.println(stringKeyStores.get(jwtRoleData.getRoleName()));
            System.err.println(secretKeyStores.get(jwtRoleData.getRoleName()));
        }
    }

    //初始化Store
    private LimitStore<String> initStore(String roleName) {
        Map<Object,Object> result=redisHashTemplate.getAll(propertiesConfig.getTokenSecretKeyStore(), roleName);
        LimitStore<String> store=new LimitStore<>(RedisSecretKeyStoreEnum.StoreMax);
        //获取完整的有效集
        for(Map.Entry<Object,Object> entry:result.entrySet()){
            store.putOne(new Container<>((Integer) entry.getKey(),entry.getValue().toString()));
        }
        return store;
    }

    //map中尝试存储密钥
    private SecretKey storeKeyByVersion(ConcurrentHashMap<Integer,SecretKey> map,String roleName, int version) {
        //从limitStore获取密钥字符串
        String stringSecretKey=stringKeyStores.get(roleName).getByVersion(version);
        if(stringSecretKey==null){
            //从redis中直接获取原密钥字符串
            stringSecretKey=redisHashTemplate.getOneColumn(propertiesConfig.getTokenSecretKeyStore(),roleName,String.valueOf(version));
            //存于limitStore
            if (stringSecretKey!=null) stringKeyStores.get(roleName).putOne(new Container<>(version,stringSecretKey));
        }
        //判断是否真实存在
        if (stringSecretKey==null) return null;
        //生成密钥并且保存Map中
        SecretKey secretKey=SecretKeyUtil.createSecretKey(stringSecretKey);
        map.put(version,secretKey);
        return secretKey;
    }

    //同步目前使用的密钥
    private void syncUseNow(String roleName) {
        Integer newCurrentVersion=redisHashTemplate.getOneColumn(propertiesConfig.getTokenSecretKeyMessage()
                ,roleName,RedisSecretKeyStoreEnum.Current_Version);
        if (newCurrentVersion==null) throw new BizException(ErrorCodeEnum.DATA_IS_EMPTY,"未初始化数据");
        //判断是否符合密钥更新条件
        if (stringKeyStores.get(roleName).getCurrentVersion()>=newCurrentVersion)return ;
        else{
            //存放该密钥
            stringKeyStores.get(roleName).putOne(new Container<>(
                    newCurrentVersion,
                    redisHashTemplate.getOneColumn(propertiesConfig.getTokenSecretKeyStore(),roleName, String.valueOf(newCurrentVersion))
            ));
            //清除Map中的SecretKey存储
            if (secretKeyStores.get(roleName).size()>=RedisSecretKeyStoreEnum.StoreMax){
                //移除上位token密钥
                secretKeyStores.get(roleName).remove(newCurrentVersion-RedisSecretKeyStoreEnum.StoreMax);
                secretKeyStores.get(roleName).remove(newCurrentVersion-RedisSecretKeyStoreEnum.StoreMax-1);
                secretKeyStores.get(roleName).remove(newCurrentVersion-RedisSecretKeyStoreEnum.StoreMax-2);
            }
            System.err.println(stringKeyStores.get(roleName));
            System.err.println(secretKeyStores.get(roleName));
        }
    }

    //根据版本获取使用的密钥
    public SecretKey getSecretKeyByVersion(String roleName,int version) {
        ConcurrentHashMap<Integer,SecretKey> map=secretKeyStores.get(roleName);
        if(map==null)return null;
        //从map中尝试获取密钥
        SecretKey secretKey=map.get(version);
        //检查原密钥是否为空
        if(secretKey==null)secretKey=storeKeyByVersion(map,roleName,version);
        if (secretKey==null) {
            //啥也没查到就抛错
            throw new BizException(ErrorCodeEnum.UNAUTHORIZED);
        }
        return secretKey;
    }

    //获取现在使用的密钥
    public SecretKeyData getUseNow(String roleName) {
        ConcurrentHashMap<Integer,SecretKey> map=secretKeyStores.get(roleName);
        if(map==null)return null;
        int currentVersion=stringKeyStores.get(roleName).getCurrentVersion();
        //获取当前密钥
        return new SecretKeyData(map.get(currentVersion),currentVersion);
    }

    public void updateUseNow(String roleName) {
        //检查是否符合时间，然后上锁
        Long nextUpdateStamp= redisHashTemplate.getOneColumn(propertiesConfig.getTokenSecretKeyMessage()
                ,roleName
                ,RedisSecretKeyStoreEnum.Next_Update_Time);
        if (nextUpdateStamp==null||nextUpdateStamp<=System.currentTimeMillis()) {
            redissonTemplate.lock(propertiesConfig.getTokenSecretKeyUpdate(),roleName,()->{
                //获取旧数据
                List<Object> oldMessage=redisHashTemplate.getColumn(propertiesConfig.getTokenSecretKeyMessage(),roleName
                        ,RedisSecretKeyStoreEnum.Current_Version,RedisSecretKeyStoreEnum.Current_Size);
                System.err.println(oldMessage);
                //旧版本号
                int oldVersion=oldMessage==null||oldMessage.getFirst()==null?0:(Integer) oldMessage.getFirst();
                //旧数量
                int oldSize=oldMessage==null||oldMessage.getLast()==null?0:(Integer) oldMessage.getLast();
                //新版本号
                int newVersion=oldVersion+1;
                //是否过大
                boolean tooBig=oldSize>=RedisSecretKeyStoreEnum.StoreMax;
                //新数量
                int newSize= tooBig?RedisSecretKeyStoreEnum.StoreMax:oldSize+1;
                //新密钥构建
                StringBuilder builder=new StringBuilder();
                for (int i = 0; i < propertiesConfig.getSecretKeySize(); i++) builder.append(CHARS.charAt(SECURE_RANDOM.nextInt(CHARS.length())));
                //获取新密钥
                String newSecretKey=builder.toString();
                System.err.println(newSecretKey);
                System.err.println(111);
                //设置新密钥
                redisHashTemplate.setOneColumn(propertiesConfig.getTokenSecretKeyStore(),roleName,newVersion,newSecretKey);
                System.err.println(111);
                //设置信息
                redisHashTemplate.setColumn(propertiesConfig.getTokenSecretKeyMessage(),roleName,Map.of(
                        RedisSecretKeyStoreEnum.Current_Version,newVersion,
                        RedisSecretKeyStoreEnum.Current_Size,newSize,
                        RedisSecretKeyStoreEnum.Next_Update_Time,String.valueOf(System.currentTimeMillis()+RedisSecretKeyStoreEnum.UpdateCooldownMillis)
                ));
                System.err.println(111);
                //删除密钥
                if (tooBig)redisHashTemplate.deleteColumn(propertiesConfig.getTokenStore(),roleName
                        ,newVersion-RedisSecretKeyStoreEnum.StoreMax
                        ,newVersion-RedisSecretKeyStoreEnum.StoreMax-1
                        ,newVersion-RedisSecretKeyStoreEnum.StoreMax-2);
                System.err.println(111);
            });
        }
    }

    public void startSyncUseNow() {
        for (JWTRoleData jwtRoleData : propertiesConfig.getJwtRoles()) {
            syncUseNow(jwtRoleData.getRoleName());
        }
    }

    public void startUpdateUseNow() {
        for (JWTRoleData jwtRoleData : propertiesConfig.getJwtRoles()) {
            updateUseNow(jwtRoleData.getRoleName());
        }
    }


    @Data
    @AllArgsConstructor
    public static class SecretKeyData{
        private SecretKey secretKey;
        private int version;
    }

}
