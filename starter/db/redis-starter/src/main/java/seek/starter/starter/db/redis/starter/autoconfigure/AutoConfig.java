package seek.starter.starter.db.redis.starter.autoconfigure;

import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import seek.starter.starter.db.redis.starter.core.*;
import seek.starter.starter.db.redis.starter.enums.PackageEnum;
import seek.starter.starter.support.config.object.db.redis.RedisKeyData;
import seek.starter.starter.support.register.bean.util.util.RegisterBeanUtil;

@AutoConfiguration(PackageEnum.Full_Package_Prefix +"AutoConfig")
public class AutoConfig {

    @Bean(PackageEnum.Full_Package_Prefix +"bean.definition")
    public static BeanDefinitionRegistryPostProcessor beanDefinitionRegistryPostProcessor() {
        return RegisterBeanUtil.quickRegistrarByClassName(RedisBitMapTemplate.class, RedisIdTemplate.class, RedisStreamTemplate.class
                ,RedisTemplate.class,RedisHashTemplate.class,RedisZsetTemplate.class, OPTTemplate.class);
    }
}
