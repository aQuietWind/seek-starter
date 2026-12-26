package seek.starter.starter.web.password.desensitization.starter.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import seek.starter.starter.web.password.desensitization.starter.enums.PackageEnum;



@ConfigurationProperties(PackageEnum.Full_Package_Prefix +"config")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PropertiesConfig {
    private int saltLen=16;
    private int hashLen=32;
    private int parallelism=4;
    private int memoryKiB=65536;
    private int iterations=3;
}
