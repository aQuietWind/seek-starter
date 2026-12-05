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
    private String requestHeaderTokenName="token";
    private String requestHeaderRequestContextName="request-context";
    private HashSet<String> allowPath=new HashSet<>();
    private HashSet<String> rejectPath=new HashSet<>();
    private BlackData ipBlack=new BlackData(3,80,
            new RedisKeyData("gateway:black:ip:caffeine:",null)
            ,new RedisKeyData("gateway:black:ip:count:",null)
            ,new CaffeineData(10000,300)
    );
    private BlackData idBlack=new BlackData(12,200
            ,new RedisKeyData("gateway:black:id:caffeine:",null)
            ,new RedisKeyData("gateway:black:id:count:",null)
            ,new CaffeineData(10000,300));
    private RedisKeyData traceId=new RedisKeyData("gateway:traceId:",null);


    public boolean checkAllowPath(String path){
        return allowPath.contains(path);
    }
    public boolean checkRejectPath(String path){
        return rejectPath.contains(path);
    }


    @Data
    @AllArgsConstructor
    public static class BlackData{
        private int blackHours;
        private int blackMillis=blackHours*(60*60*1000);
        private int blackCountEveryMinute;
        private RedisKeyData blackCaffeineRedisKeyData;
        private RedisKeyData requestCountRedisKeyData;
        private CaffeineData caffeineSetting;

        public BlackData(int blackHours,int blackCountEveryMinute,RedisKeyData blackCaffeineRedisKeyData
                ,RedisKeyData requestCountRedisKeyData,CaffeineData caffeineSetting){
            this.blackHours = blackHours;
            this.blackCountEveryMinute = blackCountEveryMinute;
            this.blackCaffeineRedisKeyData=blackCaffeineRedisKeyData;
            this.requestCountRedisKeyData=requestCountRedisKeyData;
            this.caffeineSetting=caffeineSetting;
        }
        @PostConstruct
        public void init(){
            blackCaffeineRedisKeyData.setDurationMillis((long) blackMillis);
            requestCountRedisKeyData.setDurationMillis(1000*60L);
            blackMillis=blackHours*(60*60*1000);
        }
    }
}
