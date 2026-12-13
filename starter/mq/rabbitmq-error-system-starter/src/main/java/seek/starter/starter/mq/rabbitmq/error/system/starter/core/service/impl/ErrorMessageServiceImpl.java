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
    public List<ErrorMessage> getList(int start, int need) {
        return errorMessageMapper.getList(start, need);
    }

    @Override
    public List<ErrorMessage> seek(long messageId) {
        return errorMessageMapper.seek(messageId);
    }

    @Override
    public List<ErrorMessage> getListByRedeliverCount(int start, int need) {
        return errorMessageMapper.getListByRedeliverCount(start, need);
    }

    @Override
    public Integer count(LocalDateTime startTime, LocalDateTime endTime) {
        return errorMessageMapper.count(startTime, endTime);
    }
}
