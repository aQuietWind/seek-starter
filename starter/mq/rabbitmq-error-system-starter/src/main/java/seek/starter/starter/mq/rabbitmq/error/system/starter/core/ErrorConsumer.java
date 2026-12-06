package seek.starter.starter.mq.rabbitmq.error.system.starter.core;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import seek.starter.starter.mq.rabbitmq.error.system.starter.configuration.PropertiesConfig;
import seek.starter.starter.support.config.object.mq.rabbitmq.MessageData;

@Slf4j
public class ErrorConsumer {

    @RabbitListener(queues=PropertiesConfig.ErrorQueueDestination)
    public void listen(MessageData<?> data) {

    }
}
