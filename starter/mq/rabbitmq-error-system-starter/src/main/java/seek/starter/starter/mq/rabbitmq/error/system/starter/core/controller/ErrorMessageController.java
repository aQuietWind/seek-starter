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
import seek.starter.starter.web.argument.check.web.starter.enums.ArgumentEnum;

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
    public List<ErrorMessage> getList(@RequestParam(ArgumentEnum.CheckEnum.Start) int start
            , @RequestParam(ArgumentEnum.CheckEnum.Need) int need) {
        return errorMessageService.getList(start, need);
    }

    @GetMapping(RequestPathEnum.Error_Message_Seek)
    @CooldownMark(propertiesDestination = CooldownDestinationEnum.Error_Message_Seek,ableGlobal = true)
    public List<ErrorMessage> seek(@RequestParam(RequestParamEnum.Message_Id)@CheckMark(ArgumentEnum.CheckEnum.Start) long messageId) {
        return errorMessageService.seek(messageId);
    }

    @GetMapping(RequestPathEnum.Error_Message_List_By_Count)
    @CooldownMark(propertiesDestination = CooldownDestinationEnum.Error_Message_List_By_Count,ableGlobal = true)
    public List<ErrorMessage> getListByRedeliverCount(
            @RequestParam(ArgumentEnum.CheckEnum.Start) int start
            , @RequestParam(ArgumentEnum.CheckEnum.Need) int need
    ) {
        return errorMessageService.getListByRedeliverCount(start, need);
    }

    @GetMapping(RequestPathEnum.Error_Message_Count)
    @CooldownMark(propertiesDestination = CooldownDestinationEnum.Error_Message_Count,ableGlobal = true)
    public Integer count(
            @RequestParam(ArgumentEnum.CheckEnum.StartTime) LocalDateTime startTime
            , @RequestParam(ArgumentEnum.CheckEnum.EndTime)LocalDateTime endTime) {
        return errorMessageService.count(startTime, endTime);
    }
}
