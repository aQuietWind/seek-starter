package seek.starter.starter.mq.rabbitmq.error.system.starter.core.service;

import seek.starter.starter.mq.rabbitmq.error.system.starter.support.entity.ErrorMessage;

import java.time.LocalDateTime;
import java.util.List;

public interface ErrorMessageService {
    public Integer add(ErrorMessage errorMessage);
    public List<ErrorMessage> getList(long start, int need);
    public List<ErrorMessage> getListByQueue(String queueName,long start, int need);
    public List<ErrorMessage> getListByQueueCount(String queueName,long start, int need);
    public ErrorMessage seek(long messageId);
    public List<ErrorMessage> getListByRedeliverCount(long start,int need);
    public Integer count(LocalDateTime startTime, LocalDateTime endTime);
    public void abandon(String messageId);
}
