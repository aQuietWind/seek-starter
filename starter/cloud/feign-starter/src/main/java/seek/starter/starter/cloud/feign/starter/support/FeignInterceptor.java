package seek.starter.starter.cloud.feign.starter.support;

import com.google.gson.Gson;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import seek.starter.starter.cloud.feign.starter.configure.PropertiesConfig;
import seek.starter.starter.support.config.object.web.context.RequestContext;
import seek.starter.starter.support.config.object.web.context.RequestContextStore;

@Slf4j
public class FeignInterceptor implements RequestInterceptor {
    private static final Gson gson=new Gson();

    private final PropertiesConfig propertiesConfig;
    @Autowired
    public FeignInterceptor(PropertiesConfig propertiesConfig) {
        this.propertiesConfig = propertiesConfig;
    }

    @Override
    public void apply(RequestTemplate template) {
            //获取当前Http上下文，并检查
            RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
            if (requestAttributes == null)return;
            //从tokenId线程上下文中取出tokenId
            RequestContext requestContext = RequestContextStore.get();
            log.info("requestContext:{} ,调用了feign",requestContext);
            if (requestContext != null) {
                //Feign发起远程调用时自动带上该Header
                template.header(propertiesConfig.getRequestHeaderRequestContextName(),gson.toJson(requestContext));
                //用于sentinel检测
                template.header(propertiesConfig.getSentinelAuthority().getSentinelAuthorityHeaderName()
                        , propertiesConfig.getSentinelAuthority().getSentinelAuthorityHeaderValue());
            }
    }
}