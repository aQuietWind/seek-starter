package seek.starter.starter.mq.rabbitmq.error.system.starter.support.entity;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
public class ErrorHandleRule {
    private String queueName;
    private Integer delayLevel;
    private Integer maxRedeliverCount;
    private Integer abandonCount;
    private Integer redeliverCount;
    private OffsetDateTime lastUpdateTime;
    private OffsetDateTime createTime;
}
