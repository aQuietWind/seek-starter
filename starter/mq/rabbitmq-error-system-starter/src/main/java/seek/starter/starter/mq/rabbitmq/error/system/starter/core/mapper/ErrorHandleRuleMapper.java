package seek.starter.starter.mq.rabbitmq.error.system.starter.core.mapper;

import org.apache.ibatis.annotations.Mapper;
import seek.starter.starter.mq.rabbitmq.error.system.starter.support.entity.ErrorHandleRule;

import java.util.List;

@Mapper
public interface ErrorHandleRuleMapper {
    public void add(String queueName,int delayLevel,int maxRedeliverCount);
    public List<ErrorHandleRule> getList(long start, int need);
    public List<ErrorHandleRule> getListByCount(long start, int need);
    public ErrorHandleRule seek(String queueName);
    public void update(String queueName, Integer delayLevel, Integer maxRedeliverCount);

}
