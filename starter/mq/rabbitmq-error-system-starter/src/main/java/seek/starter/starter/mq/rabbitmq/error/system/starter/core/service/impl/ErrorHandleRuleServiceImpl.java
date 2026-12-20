package seek.starter.starter.mq.rabbitmq.error.system.starter.core.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import seek.starter.starter.mq.rabbitmq.error.system.starter.core.mapper.ErrorHandleRuleMapper;
import seek.starter.starter.mq.rabbitmq.error.system.starter.core.service.ErrorHandleRuleService;
import seek.starter.starter.mq.rabbitmq.error.system.starter.support.ErrorHandleRuleCaffeine;
import seek.starter.starter.mq.rabbitmq.error.system.starter.support.entity.ErrorHandleRule;

import java.util.List;
import java.util.function.Function;

@Service
public class ErrorHandleRuleServiceImpl implements ErrorHandleRuleService {

    private final ErrorHandleRuleMapper errorHandleRuleMapper;
    private final ErrorHandleRuleCaffeine errorHandleRuleCaffeine;
    @Autowired
    public ErrorHandleRuleServiceImpl(ErrorHandleRuleMapper errorHandleRuleMapper, ErrorHandleRuleCaffeine errorHandleRuleCaffeine) {
        this.errorHandleRuleMapper = errorHandleRuleMapper;
        this.errorHandleRuleCaffeine = errorHandleRuleCaffeine;
    }

    @Override
    public void add(String queueName, int delayLevel, int maxRedeliverCount) {
        errorHandleRuleMapper.add(queueName, delayLevel, maxRedeliverCount);
        errorHandleRuleCaffeine.deleteAllCaffeine(queueName);
    }

    @Override
    public List<ErrorHandleRule> getList(long start, int need) {
        System.out.println(errorHandleRuleMapper.getList(start, need));
        return errorHandleRuleMapper.getList(start, need);
    }

    @Override
    public List<ErrorHandleRule> getListByCount(long start, int need) {
        return errorHandleRuleMapper.getListByCount(start, need);
    }

    @Override
    public ErrorHandleRule seek(String queueName) {
        return errorHandleRuleCaffeine.getAndAutoLoadOnlyRedis(queueName, errorHandleRuleMapper::seek);
    }

    @Override
    public void update(String queueName, Integer delayLevel, Integer maxRedeliverCount) {
        errorHandleRuleMapper.update(queueName, delayLevel, maxRedeliverCount);
        errorHandleRuleCaffeine.deleteAllCaffeine(queueName);
    }
}
