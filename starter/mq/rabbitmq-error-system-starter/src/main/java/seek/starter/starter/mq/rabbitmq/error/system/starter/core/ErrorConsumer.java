package seek.starter.starter.mq.rabbitmq.error.system.starter.core;

import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import seek.starter.starter.mq.rabbitmq.error.system.starter.configuration.PropertiesConfig;
import seek.starter.starter.mq.rabbitmq.error.system.starter.core.mapper.ErrorMessageMapper;
import seek.starter.starter.mq.rabbitmq.error.system.starter.core.service.ErrorHandleRuleService;
import seek.starter.starter.mq.rabbitmq.error.system.starter.core.service.ErrorMessageService;
import seek.starter.starter.mq.rabbitmq.error.system.starter.support.entity.ErrorHandleRule;
import seek.starter.starter.mq.rabbitmq.error.system.starter.support.entity.ErrorMessage;
import seek.starter.starter.mq.rabbitmq.starter.core.MQTemplate;
import seek.starter.starter.support.config.object.mq.rabbitmq.DestinationData;
import seek.starter.starter.support.config.object.mq.rabbitmq.MessageData;

import java.util.List;
import java.util.Map;

@Slf4j
public class ErrorConsumer {

    private static final Gson gson = new Gson();
    private final ErrorMessageService errorMessageService;
    private final ErrorHandleRuleService errorHandleRuleService;
    private final MQTemplate mqTemplate;
    @Autowired
    public ErrorConsumer(ErrorMessageService errorMessageService, ErrorHandleRuleService errorHandleRuleService
            , MQTemplate mqTemplate) {
        this.errorMessageService = errorMessageService;
        this.errorHandleRuleService = errorHandleRuleService;
        this.mqTemplate = mqTemplate;
    }

    @RabbitListener(queues=PropertiesConfig.ErrorQueueDestination)
    @Transactional(rollbackFor=Exception.class)
    public void listen(MessageData<?> data,Message message) {
        MessageProperties props = message.getMessageProperties();
        //原生方法拿 x-death
        List<Map<String, ?>> xDeathList = props.getXDeathHeader();
        String originQueue=null;
        if (xDeathList != null && !xDeathList.isEmpty()) {
            Map<String, ?> lastDeath = xDeathList.getFirst();
            originQueue = (String) lastDeath.get("queue");
            log.info("错误消息messageId:{},来源队列:{},来源交换机:{},原因:{}",
                    data.getMessageId(),originQueue, lastDeath.get("exchange"), lastDeath.get("reason"));
        }else {
            log.info("错误消息messageId:{},不知为何失败,destination:{},completeDelay:{},delayDestination:{}",
                    data.getMessageId(),data.getDestination(),data.isCompleteDelay(),data.getDelayDestination());
        }
        try {
            int redeliveryCount=errorMessageService.add(new ErrorMessage(data.getMessageId(), gson.toJson(data),originQueue, data.getRedeliverCount(),null,null));
            if (originQueue!=null)return;
            data.setRedeliverCount(redeliveryCount);
            //重投或者抛弃
            redeliver(data,originQueue);
        }catch (Exception e){
            String messageId="";
            if (data.getMessageId()!=null)messageId=data.getMessageId();
            log.error("消息持久化和重投逻辑失败,messageId:{}",messageId,e);
            throw e;
        }
    }

    private void redeliver(MessageData<?> messageData,String originQueue){
        //是否为延时队列的重投消息
        if (messageData.isNeedDelay()&&!messageData.isCompleteDelay()){
            messageData.ackCompleteDelay();
            mqTemplate.send(messageData);
        }
        //获取处理规则
        ErrorHandleRule rule=errorHandleRuleService.seek(originQueue);
        if (rule==null){
            errorHandleRuleService.add(originQueue,2,2);
            rule=errorHandleRuleService.seek(originQueue);
        }
        //是否需要重投
        if (messageData.getRedeliverCount()>rule.getMaxRedeliverCount()||rule.getDelayLevel()==-1){
            log.info("messageId:{},已被抛弃",messageData.getMessageId());
        }
        //正常重投
        else {
            messageData.setDestination(new DestinationData(null,originQueue));
            mqTemplate.sendDelay(messageData,rule.getDelayLevel());
        }
    }

}
