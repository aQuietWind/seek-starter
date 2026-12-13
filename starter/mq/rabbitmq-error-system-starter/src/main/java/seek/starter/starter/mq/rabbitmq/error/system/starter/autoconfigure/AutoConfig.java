package seek.starter.starter.mq.rabbitmq.error.system.starter.autoconfigure;

import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import seek.starter.starter.mq.rabbitmq.error.system.starter.configuration.ErrorExchangeConfig;
import seek.starter.starter.mq.rabbitmq.error.system.starter.configuration.PropertiesConfig;
import seek.starter.starter.mq.rabbitmq.error.system.starter.core.ErrorConsumer;
import seek.starter.starter.mq.rabbitmq.error.system.starter.core.Stuff;
import seek.starter.starter.mq.rabbitmq.error.system.starter.core.controller.ErrorHandleRuleController;
import seek.starter.starter.mq.rabbitmq.error.system.starter.core.controller.ErrorMessageController;
import seek.starter.starter.mq.rabbitmq.error.system.starter.core.controller.LoginController;
import seek.starter.starter.mq.rabbitmq.error.system.starter.core.mapper.ErrorHandleRuleMapper;
import seek.starter.starter.mq.rabbitmq.error.system.starter.core.mapper.ErrorMessageMapper;
import seek.starter.starter.mq.rabbitmq.error.system.starter.core.service.impl.ErrorHandleRuleServiceImpl;
import seek.starter.starter.mq.rabbitmq.error.system.starter.core.service.impl.ErrorMessageServiceImpl;
import seek.starter.starter.mq.rabbitmq.error.system.starter.enums.PackageEnum;
import seek.starter.starter.mq.rabbitmq.error.system.starter.support.ErrorHandleRuleCaffeine;
import seek.starter.starter.support.register.bean.util.util.RegisterBeanUtil;

@AutoConfiguration(PackageEnum.Full_Package_Prefix +"AutoConfig")
@EnableConfigurationProperties(PropertiesConfig.class)
@Import({ErrorExchangeConfig.class})
public class AutoConfig {

    @Bean(PackageEnum.Full_Package_Prefix +"bean.definition")
    public static BeanDefinitionRegistryPostProcessor beanDefinitionRegistryPostProcessor() {
        return RegisterBeanUtil.quickRegistrarByClassName(ErrorConsumer.class
                , ErrorHandleRuleController.class, ErrorMessageController.class, LoginController.class
                , ErrorHandleRuleMapper.class, ErrorMessageMapper.class, ErrorMessageServiceImpl.class
                , ErrorHandleRuleServiceImpl.class, Stuff.class, ErrorHandleRuleCaffeine.class
        );
    }
}
