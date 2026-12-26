package seek.starter.starter.mq.rabbitmq.error.system.starter.configuration;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import seek.starter.starter.mq.rabbitmq.error.system.starter.enums.PackageEnum;
import seek.starter.starter.support.config.object.common.caffeine.CaffeineData;
import seek.starter.starter.support.config.object.common.caffeine.RedisJvmCaffeineData;
import seek.starter.starter.support.config.object.db.redis.RedisKeyData;
import seek.starter.starter.support.config.object.mq.rabbitmq.BindingData;
import seek.starter.starter.support.config.object.mq.rabbitmq.ExchangeData;
import seek.starter.starter.support.config.object.mq.rabbitmq.QueueData;
import seek.starter.starter.support.config.object.web.argument.check.IntegerCheckRule;
import seek.starter.starter.support.config.object.web.argument.check.StringCheckRule;

@ConfigurationProperties(PackageEnum.Full_Package_Prefix +"config")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PropertiesConfig {
    public static final String ErrorQueueDestination="${"+ PackageEnum.Full_Package_Prefix+"config.error-binding.queue-name:q.error}";
    private ExchangeData errorExchange=new ExchangeData("ex.error",ExchangeData.Fanout);
    private BindingData errorBinding=new BindingData(errorExchange,new QueueData("q.error"),"rk.default.error");

    private RedisJvmCaffeineData ruleCaffeine=new RedisJvmCaffeineData(new RedisKeyData("rabbitmq:error:rule:caffeine:"
            ,5*60*1000L),new CaffeineData(10000,60));

    private ArgumentRule argumentRule=new ArgumentRule();

    private Authority authority=new Authority();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ArgumentRule{
        private StringCheckRule queueName=new StringCheckRule(false,false,false,50,0);
        private IntegerCheckRule delayLevel=new IntegerCheckRule(false,10,-1);
        private IntegerCheckRule maxRedeliverCount=new IntegerCheckRule(false,10,0);
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Authority{
        public static final String Jwt_Role_Name="rabbitmq--error-system-admin";
        private String name="admin";
        private String password="adminPassword";
    }
}
