package seek.starter.starter.mq.rabbitmq.error.system.starter.core.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import seek.starter.starter.db.redis.aop.help.starter.core.CooldownMark;
import seek.starter.starter.mq.rabbitmq.error.system.starter.core.mapper.ErrorHandleRuleMapper;
import seek.starter.starter.mq.rabbitmq.error.system.starter.core.service.ErrorHandleRuleService;
import seek.starter.starter.mq.rabbitmq.error.system.starter.enums.CooldownDestinationEnum;
import seek.starter.starter.mq.rabbitmq.error.system.starter.enums.RequestParamEnum;
import seek.starter.starter.mq.rabbitmq.error.system.starter.enums.RequestPathEnum;
import seek.starter.starter.support.argument.check.aop.starter.core.AbleCheckPointCut;
import seek.starter.starter.web.argument.check.web.starter.enums.ArgumentEnum;

import java.util.List;

@RestController
@RequestMapping(RequestPathEnum.Error_Handle_Rule)
@AbleCheckPointCut
public class ErrorHandleRuleController {

    private final ErrorHandleRuleService errorHandleRuleService;
    @Autowired
    public ErrorHandleRuleController(ErrorHandleRuleService errorHandleRuleService) {
        this.errorHandleRuleService = errorHandleRuleService;
    }

    @PostMapping(RequestPathEnum.Error_Handle_Rule_Add)
    @CooldownMark(propertiesDestination = CooldownDestinationEnum.Error_Handle_Rule_Add,ableGlobal = true)
    public void add(@RequestParam(RequestParamEnum.Queue_Name) String queueName
            ,@RequestParam(RequestParamEnum.Delay_Level) int delayLevel
            ,@RequestParam(RequestParamEnum.Max_Redeliver_Count) int maxRedeliverCount) {
        errorHandleRuleService.add(queueName, delayLevel, maxRedeliverCount);
    }

    @GetMapping(RequestPathEnum.Error_Handle_Rule_List)
    @CooldownMark(propertiesDestination = CooldownDestinationEnum.Error_Handle_Rule_List,ableGlobal = true)
    public List<ErrorHandleRuleMapper> getList(@RequestParam(ArgumentEnum.CheckEnum.Start) int start
            , @RequestParam(ArgumentEnum.CheckEnum.Need) int need) {
        return errorHandleRuleService.getList(start, need);
    }

    @GetMapping(RequestPathEnum.Error_Handle_Rule_List_By_Count)
    @CooldownMark(propertiesDestination = CooldownDestinationEnum.Error_Handle_Rule_List_By_Count,ableGlobal = true)
    public List<ErrorHandleRuleMapper> getListByCount(@RequestParam(ArgumentEnum.CheckEnum.Start) int start
            , @RequestParam(ArgumentEnum.CheckEnum.Need) int need) {
        return errorHandleRuleService.getListByCount(start, need);
    }

    @GetMapping(RequestPathEnum.Error_Handle_Rule_Seek)
    @CooldownMark(propertiesDestination = CooldownDestinationEnum.Error_Handle_Rule_Seek,ableGlobal = true)
    public ErrorHandleRuleMapper seek(@RequestParam(RequestParamEnum.Queue_Name) String queueName) {
        return errorHandleRuleService.seek(queueName);
    }

    @PutMapping(RequestPathEnum.Error_Handle_Rule_Update)
    @CooldownMark(propertiesDestination = CooldownDestinationEnum.Error_Handle_Rule_Update,ableGlobal = true)
    public void update(@RequestParam(RequestParamEnum.Queue_Name) String queueName
            ,@RequestParam(RequestParamEnum.Delay_Level) int delayLevel
            ,@RequestParam(RequestParamEnum.Max_Redeliver_Count) int maxRedeliverCount) {
        errorHandleRuleService.update(queueName, delayLevel, maxRedeliverCount);
    }

    @PutMapping(RequestPathEnum.Error_Handle_Rule_Default)
    @CooldownMark(propertiesDestination = CooldownDestinationEnum.Error_Handle_Rule_Default,ableGlobal = true)
    public void defaultRule(@RequestParam(RequestParamEnum.Queue_Name) String queueName
            ,@RequestParam(RequestParamEnum.Delay_Level) int delayLevel
            ,@RequestParam(RequestParamEnum.Max_Redeliver_Count) int maxRedeliverCount) {
        errorHandleRuleService.update(queueName, delayLevel, maxRedeliverCount);
    }




}
