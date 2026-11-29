package seek.starter.starter.cloud.gateway.impl.starter.core;

import org.springframework.core.annotation.Order;
import seek.starter.starter.cloud.gateway.impl.starter.enums.OrderEnum;

@Order(OrderEnum.ORDER_STATUS_REQUEST)
public class RequestCountFilter {
}
