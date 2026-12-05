package seek.starter.starter.web.web.starter.support;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import seek.starter.starter.web.web.starter.support.interceptor.InitContextInterceptor;
import seek.starter.starter.web.web.starter.support.interceptor.PathCheckInterceptor;
import seek.starter.starter.web.web.starter.support.interceptor.RequestCountInterceptor;
import seek.starter.starter.web.web.starter.support.interceptor.TokenContextInterceptor;

public class WebMvcConfigImpl implements WebMvcConfigurer {            //实现
    private final InitContextInterceptor initContextInterceptor;
    private final RequestCountInterceptor requestCountInterceptor;
    private final PathCheckInterceptor pathCheckInterceptor;
    private final TokenContextInterceptor tokenContextInterceptor;
    @Autowired
    public WebMvcConfigImpl(InitContextInterceptor initContextInterceptor,RequestCountInterceptor requestCountInterceptor,PathCheckInterceptor pathCheckInterceptor
    ,TokenContextInterceptor tokenContextInterceptor) {
        this.initContextInterceptor = initContextInterceptor;
        this.requestCountInterceptor = requestCountInterceptor;
        this.pathCheckInterceptor = pathCheckInterceptor;
        this.tokenContextInterceptor = tokenContextInterceptor;
    }
    @Override
    public void addInterceptors(InterceptorRegistry registry){
        registry.addInterceptor(initContextInterceptor)
                .addPathPatterns("/**");        //添加拦截器，且声明该拦截器将拦截所有请求，"/*"只能匹配一级路径，不能匹配"/xx1/xx2/..."
        registry.addInterceptor(requestCountInterceptor)
                .addPathPatterns("/**");
        registry.addInterceptor(pathCheckInterceptor)
                .addPathPatterns("/**");
        registry.addInterceptor(tokenContextInterceptor)
                .addPathPatterns("/**");
    }
}
