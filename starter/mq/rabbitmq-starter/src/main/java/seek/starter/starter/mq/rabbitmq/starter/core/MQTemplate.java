package seek.starter.starter.mq.rabbitmq.starter.core;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import seek.starter.starter.db.redis.starter.core.RedisIdTemplate;
import seek.starter.starter.mq.rabbitmq.starter.configuration.PropertiesConfig;
import seek.starter.starter.support.config.object.mq.rabbitmq.DestinationData;
import seek.starter.starter.support.config.object.mq.rabbitmq.MessageData;

import java.util.UUID;

@Slf4j
public class MQTemplate {

    private final RabbitTemplate rabbitTemplate;
    private final GlobalCorrelationTemplate globalCorrelationTemplate;
    private final PropertiesConfig propertiesConfig;
    private final RedisIdTemplate redisIdTemplate;

    @Autowired
    public MQTemplate(RabbitTemplate rabbitTemplate, GlobalCorrelationTemplate globalCorrelationTemplate,
                      PropertiesConfig propertiesConfig, RedisIdTemplate redisIdTemplate) {
        this.rabbitTemplate = rabbitTemplate;
        this.globalCorrelationTemplate = globalCorrelationTemplate;
        this.propertiesConfig = propertiesConfig;
        this.redisIdTemplate = redisIdTemplate;
    }

    private String generateMessageId(){
        return String.valueOf(redisIdTemplate.IdGenerateByIncrease(propertiesConfig.getMessageIdKey()));
    }

    //发送消息
    public<T> String send(T message,DestinationData destination){
        return commonSend(destination,new MessageData<>(message,destination));
    }
    //发送消息
    public<T> String send(T message,DestinationData destination,long version){
        return commonSend(destination,new MessageData<>(message,destination,version));
    }
    //发送消息
    public<T> void send(MessageData<T> messageData){
        commonSend(messageData.getDestination(),messageData);
    }

    //发送延时消息
    public <T> String sendDelay(T messageBody, DestinationData destination, int level){
        DestinationData delayDestination = propertiesConfig.getDelay().getDelayDestination(level);
        return commonSend(delayDestination,new MessageData<>(messageBody,destination,delayDestination,level));
    }
    //发送延时消息
    public <T> String sendDelay(T messageBody, DestinationData destination, int level,long version){
        DestinationData delayDestination = propertiesConfig.getDelay().getDelayDestination(level);
        return commonSend(delayDestination,new MessageData<>(messageBody,destination,delayDestination,level,version));
    }

    private <T> String commonSend(DestinationData destination,MessageData<T> messageData){
        String messageId=generateMessageId();
        messageData.setMessageId(messageId);
        rabbitTemplate.convertAndSend(destination.getExchangeName()
                ,destination.getRoutingKey()
                ,messageData
                ,msg->{
                    msg.getMessageProperties().setMessageId(messageId);
                    return msg;}
                , globalCorrelationTemplate.getCorrelation(destination,messageId));
        return messageId;
    }
}
