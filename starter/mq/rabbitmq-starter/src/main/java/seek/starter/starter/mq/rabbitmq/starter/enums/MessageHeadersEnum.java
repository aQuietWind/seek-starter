package seek.starter.starter.mq.rabbitmq.starter.enums;


import org.springframework.amqp.core.Message;

import java.util.ArrayList;

public class MessageHeadersEnum {

    public static final String Origin_Queues = "x-origin-queues";

    public static ArrayList<String> getOriginQueues(Message message) {
        Object queues=message.getMessageProperties().getHeaders().get(MessageHeadersEnum.Origin_Queues);
        System.err.println("queues:"+queues);
        if (queues instanceof ArrayList)return (ArrayList<String>) queues;
        return new ArrayList<>();
    }

    public static void autoAppendOriginQueue(Message message) {
        String queue = message.getMessageProperties().getConsumerQueue();
        ArrayList<String> queues=getOriginQueues(message);
        System.err.println("arrayQueues:"+queues);
        if (queue != null) {
            //防止重复设置
            if(queues.getLast().equals(queue))return;
            queues.add(queue);
            message.getMessageProperties().setHeader(MessageHeadersEnum.Origin_Queues, queues);
        }
    }
    public static String getPreviousOriginQueue(Message message) {
        ArrayList<String> queues=getOriginQueues(message);
        return queues.size() >=2 ? queues.get(queues.size()-2) : null;
    }
}
