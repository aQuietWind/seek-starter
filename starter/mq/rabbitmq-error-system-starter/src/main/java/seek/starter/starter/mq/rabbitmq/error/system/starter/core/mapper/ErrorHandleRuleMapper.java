package seek.starter.starter.mq.rabbitmq.error.system.starter.core.mapper;

import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ErrorHandleRuleMapper {
    public void add(String queueName,int delayLevel,int maxRedeliverCount);
    public List<ErrorHandleRuleMapper> getList(int start, int need);
    public List<ErrorHandleRuleMapper> getListByCount(int start, int need);
    public ErrorHandleRuleMapper seek(String queueName);
    public void update(String queueName, Integer delayLevel, Integer maxRedeliverCount);

}
