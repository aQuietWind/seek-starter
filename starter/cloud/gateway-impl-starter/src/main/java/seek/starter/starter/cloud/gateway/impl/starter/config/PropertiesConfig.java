package seek.starter.starter.cloud.gateway.impl.starter.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import seek.starter.starter.cloud.gateway.impl.starter.enums.PackageEnum;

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


    public boolean checkAllowPath(String path){
        return allowPath.contains(path);
    }
    public boolean checkRejectPath(String path){
        return rejectPath.contains(path);
    }
}
