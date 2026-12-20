package seek.starter.starter.mq.rabbitmq.error.system.starter.core;

import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import seek.starter.starter.mq.rabbitmq.error.system.starter.configuration.PropertiesConfig;
import seek.starter.starter.mq.rabbitmq.error.system.starter.core.service.ErrorHandleRuleService;
import seek.starter.starter.mq.rabbitmq.error.system.starter.core.service.ErrorMessageService;
import seek.starter.starter.mq.rabbitmq.error.system.starter.support.entity.ErrorHandleRule;
import seek.starter.starter.mq.rabbitmq.error.system.starter.support.entity.ErrorMessage;
import seek.starter.starter.mq.rabbitmq.starter.core.MQTemplate;
import seek.starter.starter.mq.rabbitmq.starter.enums.MessageHeadersEnum;
import seek.starter.starter.support.config.object.mq.rabbitmq.DestinationData;
import seek.starter.starter.support.config.object.mq.rabbitmq.MessageData;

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
        String originQueue= MessageHeadersEnum.getPreviousOriginQueue(message);
        log.info("错误消息messageId:{} 到达ErrorConsumer,来源队列:{}", data.getMessageId(),originQueue);
        try {
            int errorCount=errorMessageService.add(new ErrorMessage(data.getMessageId(), gson.toJson(data),originQueue, data.getRedeliverCount(),null,null,null));
            if (originQueue==null)return;
            //重投或者抛弃
            redeliver(data,originQueue,errorCount);
        }catch (Exception e){
            String messageId="";
            if (data.getMessageId()!=null)messageId=data.getMessageId();
            log.error("消息持久化或重投逻辑失败,messageId:{}",messageId,e);
            throw e;
        }
    }

    private void redeliver(MessageData<?> messageData,String originQueue,int errorCount){
        //获取处理规则
        ErrorHandleRule rule=errorHandleRuleService.seek(originQueue);
        if (rule==null){
            errorHandleRuleService.add(originQueue,2,2);
            rule=errorHandleRuleService.seek(originQueue);
        }
        //是否需要重投
        if (errorCount>rule.getMaxRedeliverCount()||rule.getDelayLevel()==-1){
            errorMessageService.abandon(messageData.getMessageId());
            log.info("messageId:{},已被抛弃",messageData.getMessageId());
            return;
        }
        messageData.setRedeliverCount(errorCount);
        //是否为延时队列的重投消息
        if (messageData.isNeedDelay()&&!messageData.isCompleteDelay()){
            messageData.ackCompleteDelay();
            mqTemplate.send(messageData);
        }
        //正常重投
        else {
            messageData.setDestination(new DestinationData(null,originQueue));
            mqTemplate.sendDelay(messageData,rule.getDelayLevel());
        }
    }
}
