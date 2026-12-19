package seek.starter.starter.mq.rabbitmq.error.system.starter.core.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import seek.starter.starter.db.redis.aop.help.starter.core.CooldownMark;
import seek.starter.starter.mq.rabbitmq.error.system.starter.core.service.LoginService;
import seek.starter.starter.mq.rabbitmq.error.system.starter.enums.CooldownDestinationEnum;
import seek.starter.starter.mq.rabbitmq.error.system.starter.enums.RequestPathEnum;
import seek.starter.starter.support.argument.check.aop.starter.core.AbleCheckPointCut;
import seek.starter.starter.support.config.object.common.common.object.dto.Result;
import seek.starter.starter.support.config.object.web.context.RequestContextStore;
import seek.starter.starter.web.argument.check.web.starter.enums.ArgumentEnum;

import java.util.List;

@RestController
@RequestMapping(RequestPathEnum.Login)
@AbleCheckPointCut
public class LoginController {
    private final LoginService loginService;
    @Autowired
    public LoginController(LoginService loginService) {
        this.loginService = loginService;
    }

    @GetMapping(RequestPathEnum.Login_Login)
    public Result<Void> login(
            @RequestParam(ArgumentEnum.CheckEnum.Name) String name
            , @RequestParam(ArgumentEnum.CheckEnum.Password) String password
            , HttpServletResponse response
    ) {
        loginService.login(RequestContextStore.get().getIpAddress(),name,password,response);
        return Result.success();
    }
}
