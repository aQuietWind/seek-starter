package seek.starter.starter.mq.rabbitmq.error.system.starter.support.entity;

import java.time.LocalDateTime;

public class ErrorHandleRule {
    private String queueName;
    private Integer delayLevel;
    private Integer maxRedeliverCount;
    private Integer throwCount;
    private Integer redeliverCount;
    private LocalDateTime lastUpdateTime;
    private LocalDateTime createTime;
}
