package seek.starter.starter.mq.rabbitmq.error.system.starter.core.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import seek.starter.starter.mq.rabbitmq.error.system.starter.core.mapper.ErrorHandleRuleMapper;
import seek.starter.starter.mq.rabbitmq.error.system.starter.core.service.ErrorHandleRuleService;
import seek.starter.starter.mq.rabbitmq.error.system.starter.support.entity.ErrorHandleRule;

import java.util.List;

@Service
public class ErrorHandleRuleServiceImpl implements ErrorHandleRuleService {

    private final ErrorHandleRuleMapper errorHandleRuleMapper;
    @Autowired
    public ErrorHandleRuleServiceImpl(ErrorHandleRuleMapper errorHandleRuleMapper) {
        this.errorHandleRuleMapper = errorHandleRuleMapper;
    }

    @Override
    public void add(String queueName, int delayLevel, int maxRedeliverCount) {
        errorHandleRuleMapper.add(queueName, delayLevel, maxRedeliverCount);
    }

    @Override
    public List<ErrorHandleRule> getList(int start, int need) {
        return errorHandleRuleMapper.getList(start, need);
    }

    @Override
    public List<ErrorHandleRule> getListByCount(int start, int need) {
        return errorHandleRuleMapper.getListByCount(start, need);
    }

    @Override
    public ErrorHandleRule seek(String queueName) {
        return errorHandleRuleMapper.seek(queueName);
    }

    @Override
    public void update(String queueName, Integer delayLevel, Integer maxRedeliverCount) {
        errorHandleRuleMapper.update(queueName, delayLevel, maxRedeliverCount);
    }
}
