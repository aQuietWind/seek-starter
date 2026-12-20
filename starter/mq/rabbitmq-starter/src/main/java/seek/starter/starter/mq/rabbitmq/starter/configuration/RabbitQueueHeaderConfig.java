package seek.starter.starter.mq.rabbitmq.starter.configuration;

import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import seek.starter.starter.mq.rabbitmq.starter.enums.MessageHeadersEnum;


@Configuration
public class RabbitQueueHeaderConfig {

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        // 收到消息、交给业务方法之前，预处理
        factory.setAfterReceivePostProcessors( message -> {
            MessageHeadersEnum.autoAppendOriginQueue(message);
            return message;
        });
        return factory;
    }
}