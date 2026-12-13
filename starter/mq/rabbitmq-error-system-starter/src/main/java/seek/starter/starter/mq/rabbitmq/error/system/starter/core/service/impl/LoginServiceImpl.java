package seek.starter.starter.mq.rabbitmq.error.system.starter.core.service.impl;

import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import seek.starter.starter.db.redis.aop.help.starter.core.CooldownMark;
import seek.starter.starter.db.redis.aop.help.starter.core.IdMark;
import seek.starter.starter.mq.rabbitmq.error.system.starter.configuration.PropertiesConfig;
import seek.starter.starter.mq.rabbitmq.error.system.starter.core.service.LoginService;
import seek.starter.starter.mq.rabbitmq.error.system.starter.enums.CooldownDestinationEnum;
import seek.starter.starter.support.config.object.common.common.object.exception.BizException;
import seek.starter.starter.support.config.object.common.common.object.exception.ErrorCodeEnum;
import seek.starter.starter.web.jwt.starter.core.TokenTemplate;

@Slf4j
@Service
public class LoginServiceImpl implements LoginService {

    private final TokenTemplate tokenTemplate;
    private final PropertiesConfig.Authority authority;
    @Autowired
    public LoginServiceImpl(TokenTemplate tokenTemplate, PropertiesConfig propertiesConfig) {
        this.tokenTemplate = tokenTemplate;
        this.authority = propertiesConfig.getAuthority();
    }

    @Override
    @CooldownMark(propertiesDestination = CooldownDestinationEnum.Login_Login)
    public void login(@IdMark String ipAddress, String name, String password, HttpServletResponse response) {
        if (authority.getName().equals(name) && authority.getPassword().equals(password)) {
            log.info("ip:{},尝试登陆成功",ipAddress);
            tokenTemplate.getAndRecordToken(7777777L,response, PropertiesConfig.Authority.Jwt_Role_Name);
        }else {
            log.warn("ip:{},name:{},password:{},尝试登陆失败",ipAddress,name,password);
            throw new BizException(ErrorCodeEnum.PARAM_ERROR,"账户或者密码错误");
        }
    }
}
