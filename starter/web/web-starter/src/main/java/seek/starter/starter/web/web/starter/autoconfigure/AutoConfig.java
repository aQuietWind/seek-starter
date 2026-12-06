package seek.starter.starter.web.web.starter.autoconfigure;

import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import seek.starter.starter.support.register.bean.util.util.RegisterBeanUtil;
import seek.starter.starter.web.web.starter.config.PropertiesConfig;
import seek.starter.starter.web.web.starter.support.GlobalRequestExceptionHandler;
import seek.starter.starter.web.web.starter.support.WebMvcConfigImpl;
import seek.starter.starter.web.web.starter.enums.PackageEnum;
import seek.starter.starter.web.web.starter.support.caffeine.IdBlackCaffeine;
import seek.starter.starter.web.web.starter.support.caffeine.IpBlackCaffeine;
import seek.starter.starter.web.web.starter.support.interceptor.InitContextInterceptor;
import seek.starter.starter.web.web.starter.support.interceptor.PathCheckInterceptor;
import seek.starter.starter.web.web.starter.support.interceptor.RequestCountInterceptor;
import seek.starter.starter.web.web.starter.support.interceptor.TokenContextInterceptor;

@AutoConfiguration(PackageEnum.Full_Package_Prefix +"AutoConfig")
@EnableConfigurationProperties(PropertiesConfig.class)
public class AutoConfig {

    @Bean(PackageEnum.Full_Package_Prefix +"bean.definition")
    public static BeanDefinitionRegistryPostProcessor beanDefinitionRegistryPostProcessor() {
        return RegisterBeanUtil.quickRegistrarByClassName(InitContextInterceptor.class
                , PathCheckInterceptor.class, TokenContextInterceptor.class, RequestCountInterceptor.class
        , GlobalRequestExceptionHandler.class, WebMvcConfigImpl.class
        , IdBlackCaffeine.class, IpBlackCaffeine.class);
    }
}
