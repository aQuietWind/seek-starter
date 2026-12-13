package seek.starter.starter.mq.rabbitmq.error.system.starter.core;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import seek.starter.starter.mq.rabbitmq.error.system.starter.configuration.PropertiesConfig;
import seek.starter.starter.mq.rabbitmq.error.system.starter.enums.RequestParamEnum;
import seek.starter.starter.support.argument.check.aop.starter.core.CheckEntry;
import seek.starter.starter.support.argument.check.aop.starter.core.CheckStore;
import seek.starter.starter.support.config.object.web.argument.check.CheckRule;

public class Stuff {
    private final PropertiesConfig propertiesConfig;
    private final CheckStore checkStore;
    @Autowired
    public Stuff(PropertiesConfig propertiesConfig, CheckStore checkStore) {
        this.propertiesConfig = propertiesConfig;
        this.checkStore = checkStore;
    }
    @PostConstruct
    public void init(){
        checkStore.putIfAbsent(
                quickBuild(RequestParamEnum.Queue_Name,String.class, propertiesConfig.getArgumentRule().getQueueName()),
                quickBuild(RequestParamEnum.Max_Redeliver_Count,Integer.class, propertiesConfig.getArgumentRule().getMaxRedeliverCount()),
                quickBuild(RequestParamEnum.Delay_Level,Integer.class, propertiesConfig.getArgumentRule().getDelayLevel())
        );
    }

    public static <T> CheckEntry<T> quickBuild(String checkName,Class<T> parameterClass,CheckRule<T> checkRule){
        return CheckEntry.quickBuildExtensionCheckEntry(checkName, parameterClass, checkRule::check);
    }
}
