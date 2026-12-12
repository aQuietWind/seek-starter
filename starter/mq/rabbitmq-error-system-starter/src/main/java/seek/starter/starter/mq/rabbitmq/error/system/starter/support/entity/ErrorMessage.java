package seek.starter.starter.mq.rabbitmq.error.system.starter.support.entity;

import java.time.LocalDateTime;

public class ErrorMessage {
    private Long messageId;
    private String data;
    private String queueName;
    private Integer redeliverCount;
    private LocalDateTime lastRedeliverTime;
    private LocalDateTime createTime;
}
