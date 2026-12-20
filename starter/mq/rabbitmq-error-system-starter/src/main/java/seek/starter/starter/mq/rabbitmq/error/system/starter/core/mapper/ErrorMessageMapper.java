package seek.starter.starter.mq.rabbitmq.error.system.starter.core.mapper;

import org.apache.ibatis.annotations.Mapper;
import seek.starter.starter.mq.rabbitmq.error.system.starter.support.entity.ErrorMessage;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface ErrorMessageMapper {
    Integer add(ErrorMessage errorMessage);
    List<ErrorMessage> getList(long start,int need);
    ErrorMessage seek(long messageId);
    List<ErrorMessage> getListByRedeliverCount(long start,int need);
    Integer count(LocalDateTime startTime, LocalDateTime endTime);
}
