package seek.starter.starter.support.config.object.common.caffeine;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CaffeineData {
    private int maxSize;
    private long expireSeconds;
}
