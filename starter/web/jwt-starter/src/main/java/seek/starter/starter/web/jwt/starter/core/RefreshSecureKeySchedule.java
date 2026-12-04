package seek.starter.starter.web.jwt.starter.core;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import seek.starter.starter.web.jwt.starter.enums.RedisSecretKeyStoreEnum;
import seek.starter.starter.web.jwt.starter.support.SecretKeyStore;


public class RefreshSecureKeySchedule {

    private final SecretKeyStore secretKeyStore;

    @Autowired
    public RefreshSecureKeySchedule(SecretKeyStore secretKeyStore) {
        this.secretKeyStore = secretKeyStore;
        System.err.println("start");
    }

    //每三小时同步一次
    @Scheduled(fixedDelay = RedisSecretKeyStoreEnum.SyncMillis)
    public void sync(){
        System.err.println("sync");
        secretKeyStore.startSyncUseNow();
    }

    //每7天同步一次
    @Scheduled(fixedDelay = RedisSecretKeyStoreEnum.UpdateCheckMillis)
    public void updateSecretKey(){
        System.err.println("updateSecretKey");
        secretKeyStore.startUpdateUseNow();
    }
}
