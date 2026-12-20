package seek.starter.starter.mq.rabbitmq.error.system.starter.core.mapper;

import org.apache.ibatis.annotations.Mapper;
import seek.starter.starter.mq.rabbitmq.error.system.starter.support.entity.ErrorHandleRule;

import java.util.List;

@Mapper
public interface ErrorHandleRuleMapper {
    void add(String queueName,int delayLevel,int maxRedeliverCount);
    List<ErrorHandleRule> getList(long start, int need);
    List<ErrorHandleRule> getListByCount(long start, int need);
    ErrorHandleRule seek(String queueName);
    void update(String queueName, Integer delayLevel, Integer maxRedeliverCount);

}
