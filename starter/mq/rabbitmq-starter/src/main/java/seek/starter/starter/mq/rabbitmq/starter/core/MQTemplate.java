package seek.starter.starter.mq.rabbitmq.starter.core;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import seek.starter.starter.db.redis.starter.core.RedisIdTemplate;
import seek.starter.starter.mq.rabbitmq.starter.configuration.PropertiesConfig;
import seek.starter.starter.support.config.object.mq.rabbitmq.DestinationData;
import seek.starter.starter.support.config.object.mq.rabbitmq.MessageData;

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
    public<T> String justSendQueue(T message, String queueName){
        MessageData<T> messageData = new MessageData<>(message,new DestinationData(null,queueName));
        return justSendQueueWithMessageId(messageData.getDestination(),messageData);
    }
    //发送消息
    public void justSendQueue(MessageData<?> messageData){
        if (messageData.getDestination().getExchangeName()!=null){
            messageData.setDestination(new DestinationData(null,messageData.getDestination().getRoutingKey()));
        }
        justSendQueue(messageData.getDestination(),messageData);
    }

    //发送消息
    public<T> String send(T message,DestinationData destination){
        return commonSendWithMessageId(destination,new MessageData<>(message,destination));
    }

    //发送消息
    public<T> String send(T message,DestinationData destination,long version){
        return commonSendWithMessageId(destination,new MessageData<>(message,destination,version));
    }

    //发送消息
    public void send(MessageData<?> messageData){
        commonSend(messageData.getDestination(),messageData);
    }

    //发送延时消息
    public void sendDelay(MessageData<?> messageData,int level){
        if(level<=0)send(messageData);
        messageData.delay(propertiesConfig.getDelay().getDelayDestination(level),level );
        commonSend(messageData.getDelayDestination(),messageData);
    }
    //发送延时消息
    public void sendDelay(MessageData<?> messageData){
        commonSend(messageData.getDelayDestination(),messageData);
    }

    //发送延时消息
    public <T> String sendDelay(T messageBody, DestinationData destination, int level){
        if (level<=0)send(messageBody,destination);
        DestinationData delayDestination = propertiesConfig.getDelay().getDelayDestination(level);
        return commonSendWithMessageId(delayDestination,new MessageData<>(messageBody,destination,delayDestination,level));
    }
    //发送延时消息
    public <T> String sendDelay(T messageBody, DestinationData destination, int level,long version){
        if (level<=0)send(messageBody,destination,version);
        DestinationData delayDestination = propertiesConfig.getDelay().getDelayDestination(level);
        return commonSendWithMessageId(delayDestination,new MessageData<>(messageBody,destination,delayDestination,level,version));
    }

    private String commonSendWithMessageId(DestinationData destination, MessageData<?> messageData){
        messageData.setMessageId(generateMessageId());
        return commonSend(destination,messageData);
    }

    private String justSendQueueWithMessageId(DestinationData destination, MessageData<?> messageData){
        messageData.setMessageId(generateMessageId());
        return justSendQueue(destination,messageData);
    }

    private String commonSend(DestinationData destination, MessageData<?> messageData){
        String messageId=generateMessageId();
        rabbitTemplate.convertAndSend(destination.getExchangeName()
                ,destination.getRoutingKey()
                ,messageData
                ,msg->{
                    msg.getMessageProperties().setMessageId(messageId);
                    return msg;}
                , globalCorrelationTemplate.getCorrelation(destination,messageId));
        return messageId;
    }
    private String justSendQueue(DestinationData destination, MessageData<?> messageData){
        String messageId=generateMessageId();
        rabbitTemplate.convertAndSend(destination.getRoutingKey()
                ,messageData
                ,msg->{
                    msg.getMessageProperties().setMessageId(messageId);
                    return msg;}
                , globalCorrelationTemplate.getCorrelation(destination,messageId));
        return messageId;
    }
}
