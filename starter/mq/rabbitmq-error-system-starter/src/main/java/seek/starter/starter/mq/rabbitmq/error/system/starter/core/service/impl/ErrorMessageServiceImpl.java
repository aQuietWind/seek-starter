package seek.starter.starter.mq.rabbitmq.error.system.starter.core.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import seek.starter.starter.mq.rabbitmq.error.system.starter.core.mapper.ErrorMessageMapper;
import seek.starter.starter.mq.rabbitmq.error.system.starter.core.service.ErrorMessageService;
import seek.starter.starter.mq.rabbitmq.error.system.starter.support.entity.ErrorMessage;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ErrorMessageServiceImpl implements ErrorMessageService {

    private final ErrorMessageMapper errorMessageMapper;
    @Autowired
    public ErrorMessageServiceImpl(ErrorMessageMapper errorMessageMapper) {
        this.errorMessageMapper = errorMessageMapper;
    }

    @Override
    public Integer add(ErrorMessage errorMessage) {
        return errorMessageMapper.add(errorMessage);
    }

    @Override
    public List<ErrorMessage> getList(long start, int need) {
        return errorMessageMapper.getList(start, need);
    }

    @Override
    public List<ErrorMessage> getListByQueue(String queueName, long start, int need) {
        return errorMessageMapper.getListByQueue(queueName, start, need);
    }
    @Override
    public List<ErrorMessage> getListByQueueCount(String queueName, long start, int need) {
        return errorMessageMapper.getListByQueueCount(queueName, start, need);
    }

    @Override
    public ErrorMessage seek(long messageId) {
        return errorMessageMapper.seek(String.valueOf(messageId));
    }

    @Override
    public List<ErrorMessage> getListByRedeliverCount(long start, int need) {
        return errorMessageMapper.getListByRedeliverCount(start, need);
    }

    @Override
    public Integer count(LocalDateTime startTime, LocalDateTime endTime) {
        return errorMessageMapper.count(startTime, endTime);
    }

    @Override
    public void abandon(String messageId) {
        errorMessageMapper.abandon(messageId);
    }
}
