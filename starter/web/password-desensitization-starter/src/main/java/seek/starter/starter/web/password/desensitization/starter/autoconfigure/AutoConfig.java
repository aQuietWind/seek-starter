package seek.starter.starter.web.password.desensitization.starter.autoconfigure;


import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import seek.starter.starter.web.password.desensitization.starter.config.PropertiesConfig;
import seek.starter.starter.web.password.desensitization.starter.enums.PackageEnum;

@AutoConfiguration(PackageEnum.Full_Package_Prefix +"AutoConfig")
@EnableConfigurationProperties(PropertiesConfig.class)
public class AutoConfig {

    //密码加密器
    @Bean("passwordDesensitizationPasswordEncoder")
    public PasswordEncoder passwordEncoder(PropertiesConfig propertiesConfig) {
        return new Argon2PasswordEncoder(propertiesConfig.getSaltLen(),propertiesConfig.getHashLen()
                ,propertiesConfig.getParallelism(),propertiesConfig.getMemoryKiB(),propertiesConfig.getIterations());
    }
}