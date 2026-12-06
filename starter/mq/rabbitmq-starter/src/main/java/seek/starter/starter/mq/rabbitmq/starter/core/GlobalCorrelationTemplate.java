package seek.starter.starter.mq.rabbitmq.starter.core;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import seek.starter.starter.support.config.object.common.common.object.function.RunWithReturnParamFunction;
import seek.starter.starter.support.config.object.common.common.object.function.RunWithReturnTwoParamFunction;
import seek.starter.starter.support.config.object.common.common.object.function.RunWithTwoParams;
import seek.starter.starter.support.config.object.mq.rabbitmq.DestinationData;

import java.util.UUID;
import java.util.function.BiConsumer;

@Slf4j
@Data
@NoArgsConstructor
public class GlobalCorrelationTemplate {

    private RunWithReturnTwoParamFunction<BiConsumer<CorrelationData.Confirm,Throwable>,DestinationData,String> getCallback=
            (destination,messageId)->
        (confirm, throwable) -> {
            if (throwable != null) log.error("Exchange:{}发送消息到RoutingKey:{},发生异常,该消息的messageId:{}"
                        ,destination.getExchangeName(), destination.getRoutingKey(), messageId);
            if (!confirm.isAck()) log.error("Exchange:{}发送消息到RoutingKey:{},未能成功到达交换机,该消息的messageId:{}"
                        ,destination.getExchangeName(), destination.getRoutingKey(), messageId);
        };

    public GlobalCorrelationTemplate(RunWithReturnTwoParamFunction<BiConsumer<CorrelationData.Confirm,Throwable>,DestinationData,String> getCallback) {
        this.getCallback=getCallback;
    }

    public CorrelationData createCorrelationData(DestinationData destination, String messageId) {
        //生成一个带有id的correlationData
        CorrelationData correlationData = new CorrelationData(messageId);
        //设置回调函数
        correlationData.getFuture().whenComplete(getCallback.run(destination,messageId));
        return correlationData;
    }

    //产生CorrelationData
    public CorrelationData getCorrelation(DestinationData destination){
        //生成一个带有随机id的correlationData
        return createCorrelationData(destination, UUID.randomUUID().toString());
    }

    //产生CorrelationData
    public CorrelationData getCorrelation(DestinationData destination, String messageId){
        //生成一个带有指定id的correlationData
        return createCorrelationData(destination,messageId);
    }
}
