package seek.starter.starter.web.jwt.starter.autoconfigure;

import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import seek.starter.starter.support.register.bean.util.util.RegisterBeanUtil;
import seek.starter.starter.web.jwt.starter.config.PropertiesConfig;
import seek.starter.starter.web.jwt.starter.support.JWTTemplate;
import seek.starter.starter.web.jwt.starter.support.RefreshSecureKeySchedule;
import seek.starter.starter.web.jwt.starter.support.SecretKeyStore;
import seek.starter.starter.web.jwt.starter.core.TokenTemplate;
import org.springframework.context.annotation.Bean;
import seek.starter.starter.web.jwt.starter.enums.PackageEnum;

@AutoConfiguration(PackageEnum.Full_Package_Prefix +"AutoConfig")
@EnableConfigurationProperties(PropertiesConfig.class)
public class AutoConfig {

    @Bean(PackageEnum.Full_Package_Prefix +"bean.definition")
    public static BeanDefinitionRegistryPostProcessor beanDefinitionRegistryPostProcessor() {
        return RegisterBeanUtil.quickRegistrarByClassName(JWTTemplate.class, TokenTemplate.class
                , SecretKeyStore.class, RefreshSecureKeySchedule.class);
    }
}
