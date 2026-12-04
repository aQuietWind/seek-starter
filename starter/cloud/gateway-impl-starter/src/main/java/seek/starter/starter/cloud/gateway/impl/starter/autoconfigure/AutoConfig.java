package seek.starter.starter.cloud.gateway.impl.starter.autoconfigure;

import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import seek.starter.starter.cloud.gateway.impl.starter.core.*;
import seek.starter.starter.cloud.gateway.impl.starter.enums.PackageEnum;
import seek.starter.starter.support.register.bean.util.util.RegisterBeanUtil;

@AutoConfiguration(PackageEnum.Full_Package_Prefix +"AutoConfig")
public class AutoConfig {

    @Bean(PackageEnum.Full_Package_Prefix +"bean.definition")
    public static BeanDefinitionRegistryPostProcessor beanDefinitionRegistryPostProcessor() {
        return RegisterBeanUtil.quickRegistrarByClassName(ContextPutFilter.class, InitContextFilter.class, PathCheckFilter.class
                , RequestCountFilter.class, ServerOpenCheckFilter.class, TokenCheckFilter.class);
    }
}
