package seek.starter.starter.mq.rabbitmq.error.system.starter.autoconfigure;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import seek.starter.starter.mq.rabbitmq.error.system.starter.configuration.ErrorExchangeBindingConfig;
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
import seek.starter.starter.mq.rabbitmq.error.system.starter.core.service.impl.LoginServiceImpl;
import seek.starter.starter.mq.rabbitmq.error.system.starter.enums.PackageEnum;
import seek.starter.starter.mq.rabbitmq.error.system.starter.support.ErrorHandleRuleCaffeine;
import seek.starter.starter.mq.rabbitmq.starter.util.BindingRegisterBeanUtil;
import seek.starter.starter.support.register.bean.util.util.RegisterBeanUtil;

import java.util.List;

@AutoConfiguration(PackageEnum.Full_Package_Prefix +"AutoConfig")
@EnableConfigurationProperties(PropertiesConfig.class)
@Import({ ErrorExchangeBindingConfig.class})
@MapperScan("seek.starter.starter.mq.rabbitmq.error.system.starter.core.mapper")
public class AutoConfig {

    @Bean(PackageEnum.Full_Package_Prefix +"bean.definition")
    public static BeanDefinitionRegistryPostProcessor beanDefinitionRegistryPostProcessor() {
        return RegisterBeanUtil.quickRegistrarByClassName(ErrorConsumer.class, LoginServiceImpl.class
                , ErrorHandleRuleController.class, ErrorMessageController.class, LoginController.class
                , ErrorMessageServiceImpl.class, ErrorHandleRuleServiceImpl.class, Stuff.class, ErrorHandleRuleCaffeine.class
        );

    }    //创建异常处理交换机
    @Bean
    public BeanDefinitionRegistryPostProcessor rabbitmqErrorExchangeSystemBeanRegistry(PropertiesConfig propertiesConfig) {
        return BindingRegisterBeanUtil.quickRegistrar(
                PackageEnum.appendByFullPackage("ErrorExchangeBinding")
                , List.of(propertiesConfig.getErrorExchange())
                , List.of(propertiesConfig.getErrorBinding()));
    }
}
