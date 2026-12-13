package seek.starter.starter.mq.rabbitmq.error.system.starter.support.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ErrorMessage {
    @NonNull
    private String messageId;
    @NonNull
    private String data;
    private String queueName;
    private Integer redeliverCount;
    private LocalDateTime lastRedeliverTime;
    private LocalDateTime createTime;
}
