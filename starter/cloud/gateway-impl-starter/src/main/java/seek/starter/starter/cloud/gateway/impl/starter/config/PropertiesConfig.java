package seek.starter.starter.cloud.gateway.impl.starter.config;

import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import seek.starter.starter.cloud.gateway.impl.starter.enums.PackageEnum;
import seek.starter.starter.support.config.object.common.caffeine.CaffeineData;
import seek.starter.starter.support.config.object.db.redis.RedisKeyData;

import java.util.HashSet;

@ConfigurationProperties(PackageEnum.Full_Package_Prefix +"config")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PropertiesConfig {
    private String requestHeaderIpAddressName="x-forwarded-for";
    private String requestCookieTokenName ="seek-token";
    private String requestHeaderRequestContextName="request-context";
    private HashSet<String> allowPath=new HashSet<>();
    private HashSet<String> rejectPath=new HashSet<>();
    private RedisKeyData traceIdRedisKey =new RedisKeyData("gateway:traceId:",null);
    private BlackData ipBlack=new BlackData(3,80,
            new RedisKeyData("gateway:black:ip:caffeine:",null)
            ,new RedisKeyData("gateway:black:ip:count:",null)
            ,new CaffeineData(10000,300)
    );
    private BlackData idBlack=new BlackData(12,200
            ,new RedisKeyData("gateway:black:id:caffeine:",null)
            ,new RedisKeyData("gateway:black:id:count:",null)
            ,new CaffeineData(10000,300));


    public boolean checkAllowPath(String path){
        return allowPath.contains(path);
    }
    public boolean checkRejectPath(String path){
        return rejectPath.contains(path);
    }

    @PostConstruct
    public void init(){
        ipBlack.syncData();
        idBlack.syncData();
    }

    @Data
    @AllArgsConstructor
    public static class BlackData{
        private int blackHours;
        private int blackMillis=blackHours*(60*60*1000);
        private int blackCountEveryMinute;
        private RedisKeyData blackCaffeineRedisKey;
        private RedisKeyData requestCountRedisKey;
        private CaffeineData caffeineSetting;

        public BlackData(int blackHours, int blackCountEveryMinute, RedisKeyData blackCaffeineRedisKey
                , RedisKeyData requestCountRedisKey, CaffeineData caffeineSetting){
            this.blackHours = blackHours;
            this.blackCountEveryMinute = blackCountEveryMinute;
            this.blackCaffeineRedisKey = blackCaffeineRedisKey;
            this.requestCountRedisKey = requestCountRedisKey;
            this.caffeineSetting=caffeineSetting;
        }
        public void syncData(){
            blackCaffeineRedisKey.setDurationMillis((long) blackMillis);
            requestCountRedisKey.setDurationMillis(1000*60L);
            blackMillis=blackHours*(60*60*1000);
        }
    }
}
