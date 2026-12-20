package seek.starter.starter.mq.rabbitmq.error.system.starter.core.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import seek.starter.starter.db.redis.aop.help.starter.core.CooldownMark;
import seek.starter.starter.mq.rabbitmq.error.system.starter.core.service.ErrorMessageService;
import seek.starter.starter.mq.rabbitmq.error.system.starter.enums.CooldownDestinationEnum;
import seek.starter.starter.mq.rabbitmq.error.system.starter.enums.RequestParamEnum;
import seek.starter.starter.mq.rabbitmq.error.system.starter.enums.RequestPathEnum;
import seek.starter.starter.mq.rabbitmq.error.system.starter.support.entity.ErrorMessage;
import seek.starter.starter.support.argument.check.aop.starter.core.AbleCheckPointCut;
import seek.starter.starter.support.argument.check.aop.starter.core.CheckMark;
import seek.starter.starter.support.config.object.common.common.object.dto.Result;
import seek.starter.starter.web.argument.check.web.starter.enums.ArgumentEnum;

import javax.xml.namespace.QName;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping(RequestPathEnum.Error_Message)
@AbleCheckPointCut
public class ErrorMessageController {
    private final ErrorMessageService errorMessageService;
    @Autowired
    public ErrorMessageController(ErrorMessageService errorMessageService) {
        this.errorMessageService = errorMessageService;
    }

    @GetMapping(RequestPathEnum.Error_Message_List)
    @CooldownMark(propertiesDestination = CooldownDestinationEnum.Error_Message_List,ableGlobal = true)
    public Result<List<ErrorMessage>> getList(
            @RequestParam(ArgumentEnum.CheckEnum.Start) long start
            , @RequestParam(ArgumentEnum.CheckEnum.Need) int need
    ) {
        return Result.success(errorMessageService.getList(start, need));
    }

    @GetMapping(RequestPathEnum.Error_Message_List_By_Queue)
    @CooldownMark(propertiesDestination = CooldownDestinationEnum.Error_Message_List,ableGlobal = true)
    public Result<List<ErrorMessage>> getListByQueue(
            @RequestParam(RequestParamEnum.Queue_Name) String queueName
            , @RequestParam(ArgumentEnum.CheckEnum.Start) long start
            , @RequestParam(ArgumentEnum.CheckEnum.Need) int need
    ) {
        return Result.success(errorMessageService.getListByQueue(queueName,start, need));
    }

    @GetMapping(RequestPathEnum.Error_Message_List_By_Queue_Count)
    @CooldownMark(propertiesDestination = CooldownDestinationEnum.Error_Message_List_By_Count,ableGlobal = true)
    public Result<List<ErrorMessage>> getListByQueueCount(
            @RequestParam(RequestParamEnum.Queue_Name) String queueName
            , @RequestParam(ArgumentEnum.CheckEnum.Start) long start
            , @RequestParam(ArgumentEnum.CheckEnum.Need) int need
    ) {
        return Result.success(errorMessageService.getListByQueueCount(queueName,start, need));
    }

    @GetMapping(RequestPathEnum.Error_Message_Seek)
    @CooldownMark(propertiesDestination = CooldownDestinationEnum.Error_Message_Seek,ableGlobal = true)
    public Result<ErrorMessage> seek(
            @RequestParam(RequestParamEnum.Message_Id)@CheckMark(ArgumentEnum.CheckEnum.Start) long messageId
    ) {
        return Result.success(errorMessageService.seek(messageId));
    }

    @GetMapping(RequestPathEnum.Error_Message_List_By_Count)
    @CooldownMark(propertiesDestination = CooldownDestinationEnum.Error_Message_List_By_Count,ableGlobal = true)
    public Result<List<ErrorMessage>> getListByRedeliverCount(
            @RequestParam(ArgumentEnum.CheckEnum.Start) long start
            , @RequestParam(ArgumentEnum.CheckEnum.Need) int need
    ) {
        return Result.success(errorMessageService.getListByRedeliverCount(start, need));
    }

    @GetMapping(RequestPathEnum.Error_Message_Count)
    @CooldownMark(propertiesDestination = CooldownDestinationEnum.Error_Message_Count,ableGlobal = true)
    public Result<Integer> count(
            @RequestParam(ArgumentEnum.CheckEnum.StartTime) LocalDateTime startTime
            , @RequestParam(ArgumentEnum.CheckEnum.EndTime)LocalDateTime endTime) {
        return Result.success(errorMessageService.count(startTime, endTime));
    }
}
