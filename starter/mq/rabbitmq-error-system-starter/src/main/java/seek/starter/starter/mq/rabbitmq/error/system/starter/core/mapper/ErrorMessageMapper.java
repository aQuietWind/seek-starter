package seek.starter.starter.mq.rabbitmq.error.system.starter.core.mapper;

import org.apache.ibatis.annotations.Mapper;
import seek.starter.starter.mq.rabbitmq.error.system.starter.support.entity.ErrorMessage;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface ErrorMessageMapper {
    public Integer add(ErrorMessage errorMessage);
    public List<ErrorMessage> getList(int start,int need);
    public List<ErrorMessage> seek(long messageId);
    public List<ErrorMessage> getListByRedeliverCount(int start,int need);
    public Integer count(LocalDateTime startTime, LocalDateTime endTime);
}
