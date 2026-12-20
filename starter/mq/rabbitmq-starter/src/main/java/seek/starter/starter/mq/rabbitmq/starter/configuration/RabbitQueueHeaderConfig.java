package seek.starter.starter.mq.rabbitmq.starter.configuration;

import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.rabbit.config.ContainerCustomizer;
import org.springframework.amqp.rabbit.listener.AbstractMessageListenerContainer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import seek.starter.starter.mq.rabbitmq.starter.enums.MessageHeadersEnum;

@Configuration
public class RabbitQueueHeaderConfig {

    @Bean("rabbitMQConsumerAppendOriginQueueBean")
    public ContainerCustomizer<AbstractMessageListenerContainer> containerCustomizer() {
        return container -> {
            MessagePostProcessor processor = message -> {
                System.err.println("进行预处理");
                MessageHeadersEnum.autoAppendOriginQueue(message);
                return message;
            };
            //add处理器
            container.addAfterReceivePostProcessors(processor);
        };
    }

}