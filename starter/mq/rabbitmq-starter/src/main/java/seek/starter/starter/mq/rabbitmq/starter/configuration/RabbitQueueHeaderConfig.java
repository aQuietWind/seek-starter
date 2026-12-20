package seek.starter.starter.mq.rabbitmq.starter.configuration;

import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.rabbit.config.ContainerCustomizer;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import seek.starter.starter.mq.rabbitmq.starter.enums.MessageHeadersEnum;

@Configuration
public class RabbitQueueHeaderConfig{

    @Bean("rabbitMQConsumerAppendOriginQueueBean")
    public ContainerCustomizer<SimpleMessageListenerContainer> containerCustomizer() {
        return container -> {
            MessagePostProcessor processor = message -> {
                MessageHeadersEnum.autoAppendOriginQueue(message);
                return message;
            };
            //add处理器
            container.addAfterReceivePostProcessors(processor);
        };
    }

}