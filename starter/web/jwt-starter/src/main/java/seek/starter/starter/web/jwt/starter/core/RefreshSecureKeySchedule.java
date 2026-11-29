package seek.starter.starter.web.jwt.starter.core;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import seek.starter.starter.db.redis.starter.core.RedisTemplate;
import seek.starter.starter.support.config.object.web.jwt.JWTRoleData;
import seek.starter.starter.web.jwt.starter.config.PropertiesConfig;
import seek.starter.starter.web.jwt.starter.enums.RedisSecretKeyStoreEnum;

import java.util.HashMap;

public class RefreshSecureKeySchedule {

    private final SecretKeyStore secretKeyStore;

    @Autowired
    public RefreshSecureKeySchedule(SecretKeyStore secretKeyStore) {
        this.secretKeyStore = secretKeyStore;
    }

    //每三小时同步一次
    @Scheduled(fixedDelay = RedisSecretKeyStoreEnum.SyncMillis)
    public void sync(){
        secretKeyStore.startSyncUseNow();
    }

    //每三小时同步一次
    @Scheduled(fixedDelay = RedisSecretKeyStoreEnum.updateCheckMillis)
    public void updateSecretKey(){
        secretKeyStore.startUpdateUseNow();
    }
}
