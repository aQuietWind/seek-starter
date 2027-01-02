package seek.starter.starter.web.web.test.starter.core;


import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.util.UriBuilder;
import seek.starter.starter.support.config.object.common.common.object.dto.Result;
import seek.starter.starter.support.config.object.common.common.object.exception.BizException;
import seek.starter.starter.support.config.object.common.common.object.exception.ErrorCodeEnum;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


@Log4j2
public class TestWebTemplate {

    private final ConcurrentHashMap<String, List<String>> pathMap=new ConcurrentHashMap<>();
    private final WebTestClient webTestClient;
    private String defaultPath="";

    public TestWebTemplate(String addr,String port,String defaultPath,String defaultCookieName,String defaultCookieValue) {
        this.webTestClient=WebTestClient.bindToServer().baseUrl("http://"+addr+":"+port)
                .defaultCookie(defaultCookieName,defaultCookieValue).build();
        if (defaultPath!=null) this.defaultPath=defaultPath;
    }

    public TestWebTemplate(String port,String defaultPath,String defaultCookieName,String defaultCookieValue) {
        this.webTestClient=WebTestClient.bindToServer().baseUrl("http://localhost"+":"+port)
                .defaultCookie(defaultCookieName,defaultCookieValue).build();
        if (defaultPath!=null) this.defaultPath=defaultPath;
    }
    public TestWebTemplate(String addr,String port,String defaultPath) {
        this.webTestClient=WebTestClient.bindToServer().baseUrl("http://"+addr+":"+port).build();
        if (defaultPath!=null) this.defaultPath=defaultPath;
    }

    public TestWebTemplate(String port,String defaultPath) {
        this.webTestClient=WebTestClient.bindToServer().baseUrl("http://localhost"+":"+port).build();
        if (defaultPath!=null) this.defaultPath=defaultPath;
    }

    public Result<?> get(String path,  ErrorCodeEnum errorCodeEnum ,Object... params) {
        WebTestClient.ResponseSpec response=webTestClient.get()
                .uri(uriBuilder -> buildUri(uriBuilder,defaultPath+path, params))
                .exchange();
        return checkResponse(response,errorCodeEnum);
    }

    public Result<?> post(String path,  ErrorCodeEnum errorCodeEnum,Object bodyValue,Object... params) {
        WebTestClient.ResponseSpec response=webTestClient.post()
                .uri(uriBuilder -> buildUri(uriBuilder,defaultPath+path, params))
                .bodyValue(bodyValue)
                .exchange();
        return checkResponse(response,errorCodeEnum);
    }

    public Result<?> post(String path, ErrorCodeEnum errorCodeEnum, Object ...params) {
        WebTestClient.ResponseSpec response=webTestClient.post()
                .uri(uriBuilder -> buildUri(uriBuilder,defaultPath+path, params))
                .exchange();
        return checkResponse(response,errorCodeEnum);
    }

    public Result<?> request(HttpMethod httpMethod, String path, ErrorCodeEnum errorCodeEnum,Object bodyValue, Object ... params) {
        WebTestClient.ResponseSpec response=webTestClient.method(httpMethod)
                .uri(uriBuilder -> buildUri(uriBuilder,defaultPath+path, params))
                .bodyValue(bodyValue)
                .exchange();
        return checkResponse(response,errorCodeEnum);
    }

    public Result<?> request(HttpMethod httpMethod, String path,ErrorCodeEnum errorCodeEnum,Object... params ) {
        WebTestClient.ResponseSpec response=webTestClient.method(httpMethod)
                .uri(uriBuilder -> buildUri(uriBuilder,defaultPath+path, params))
                .exchange();
        return checkResponse(response,errorCodeEnum);
    }

    public void putPath(String path,String ... paramNames) {
        pathMap.put(defaultPath+path,List.of(paramNames));
    }
    public void putPath(Map<String,List<String>> paths) {
        for(Map.Entry<String,List<String>> path:paths.entrySet()){
            pathMap.put(defaultPath+path.getKey(),path.getValue());
        }
    }




    public Result<?> checkResponse(WebTestClient.ResponseSpec response,ErrorCodeEnum errorCodeEnum) {
        Result<?> result= response.returnResult(Result.class).getResponseBody().blockFirst();
        System.err.println("===================================================\n\r" +
                "请求结果:"
                +result+"\n\r"
                +"===================================================");
        //校验是否合规抛错
        if (result==null){
            log.error("请求返回数据为空,未得到期望数据");
            throw new BizException(ErrorCodeEnum.DATA_NOT_FOUND,"请求返回数据为空,未得到期望数据");
        }
        if (errorCodeEnum!=null){
            errorThrow(result,errorCodeEnum.getCode());
        }
        else if(result.getCode()!= 200){
            errorThrow(result,200);
        }
        return result;
    }

    private void errorThrow(Result<?> result,int code){
        log.error("期望:{},但得到:{}",code,result);
        throw new BizException(ErrorCodeEnum.ERROR_USE,"期望:"+code+",但得到:"+result);
    }

    private URI buildUri(UriBuilder uriBuilder, String path, Object[] params){
        String realPath=defaultPath+path;
        uriBuilder.path(realPath);
        if(params!=null&&params.length>0){
            List<String> paramNames=pathMap.get(realPath);
            for(int i=0;i<paramNames.size();i++) uriBuilder.queryParam(paramNames.get(i),params[i]);
        }
        return uriBuilder.build();
    }


}
