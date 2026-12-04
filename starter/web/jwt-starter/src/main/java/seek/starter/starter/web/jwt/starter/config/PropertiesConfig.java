package seek.starter.starter.web.jwt.starter.config;

import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import seek.starter.starter.support.config.object.db.redis.RedisKeyData;
import seek.starter.starter.support.config.object.web.jwt.JWTRoleData;
import seek.starter.starter.web.jwt.starter.enums.PackageEnum;
import seek.starter.starter.web.jwt.starter.enums.RedisSecretKeyStoreEnum;

import java.util.HashMap;


@ConfigurationProperties(PackageEnum.Full_Package_Prefix +"config")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PropertiesConfig {
    private JWTGlobalData jwtGlobalData=new JWTGlobalData();
    private RedisKeyData tokenStore=new RedisKeyData("jwt:token:store:",null);
    private RedisKeyData tokenSecretKeyStore =new RedisKeyData("jwt:secretKey:store:",null);
    private RedisKeyData tokenSecretKeyMessage =new RedisKeyData("jwt:secretKey:store:message:",null);
    private RedisKeyData tokenSecretKeyUpdate =new RedisKeyData("jwt:secretKey:store:update:",null);
    private Integer secretKeySize=40;
    private JWTRoleData[] jwtRoles;
    private HashMap<String,String> roleNames=new HashMap<>();
    private HashMap<String,JWTRoleData> jwtRolesMap=new HashMap<>();
    //七天保存期
    private Long tokenExpireMillis= RedisSecretKeyStoreEnum.UpdateCooldownMillis;

    @PostConstruct
    public void init(){
        for (JWTRoleData jwtRoleData:jwtRoles){
            roleNames.put(jwtRoleData.getHeaderSign(),jwtRoleData.getRoleName());
            jwtRolesMap.put(jwtRoleData.getRoleName(),jwtRoleData);
            System.err.println(jwtRoleData);
        }
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class JWTGlobalData {
        private String tokenHeaderSeparator="-";
        private String requestHeaderTokenName="seek-token";
        private String requestHeaderTokenIdName="seek-token-id";
        private Integer maxStore=3;
    }
}
