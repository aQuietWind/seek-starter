package seek.starter.starter.cloud.cloud.web.starter.autoconfigure;

import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import seek.starter.starter.support.register.bean.util.util.RegisterBeanUtil;
import seek.starter.starter.cloud.cloud.web.starter.config.PropertiesConfig;
import seek.starter.starter.cloud.cloud.web.starter.support.GlobalRequestExceptionHandler;
import seek.starter.starter.cloud.cloud.web.starter.support.ContextInterceptor;
import seek.starter.starter.cloud.cloud.web.starter.support.WebMvcConfigImpl;
import seek.starter.starter.cloud.cloud.web.starter.enums.PackageEnum;

@AutoConfiguration(PackageEnum.Full_Package_Prefix +"AutoConfig")
@EnableConfigurationProperties(PropertiesConfig.class)
public class AutoConfig {

    @Bean(PackageEnum.Full_Package_Prefix +"bean.definition")
    public static BeanDefinitionRegistryPostProcessor beanDefinitionRegistryPostProcessor() {
        return RegisterBeanUtil.quickRegistrarByClassName(ContextInterceptor.class, GlobalRequestExceptionHandler.class, WebMvcConfigImpl.class);
    }
}
