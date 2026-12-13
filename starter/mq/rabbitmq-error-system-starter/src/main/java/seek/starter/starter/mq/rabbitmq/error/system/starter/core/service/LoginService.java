package seek.starter.starter.mq.rabbitmq.error.system.starter.core.service;

import jakarta.servlet.http.HttpServletResponse;

public interface LoginService {
    public void login(String ipAddress,String name, String password, HttpServletResponse response);
}
