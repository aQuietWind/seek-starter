package seek.starter.starter.mq.rabbitmq.error.system.starter.support.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import java.time.OffsetDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ErrorMessage {
    @NonNull
    private String messageId;
    @NonNull
    private String data;
    private String queueName;
    private Integer errorCount;
    private OffsetDateTime lastRedeliverTime;
    private OffsetDateTime createTime;
    private Boolean abandoned;
}
