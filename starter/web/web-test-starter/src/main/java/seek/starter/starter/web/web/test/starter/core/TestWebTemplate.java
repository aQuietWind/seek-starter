package seek.starter.starter.web.web.test.starter.core;


import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.reactive.server.WebTestClient;
import seek.starter.starter.support.config.object.common.common.object.dto.Result;
import seek.starter.starter.support.config.object.common.common.object.exception.BizException;
import seek.starter.starter.support.config.object.common.common.object.exception.ErrorCodeEnum;

import java.util.Map;


@Log4j2
public class TestWebTemplate {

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

    public Result<?> get(String path, Map<String,Object> params, ErrorCodeEnum errorCodeEnum) {
        WebTestClient.ResponseSpec response=webTestClient.get().uri(uriBuilder ->
                {
                    uriBuilder.path(defaultPath+path);
                    if(params!=null&& !params.isEmpty()){
                        for(Map.Entry<String,Object> entry:params.entrySet()) uriBuilder.queryParam(entry.getKey(),entry.getValue());
                    }
                    return uriBuilder.build();
                }).exchange();
        return checkResponse(response,errorCodeEnum);
    }

    public Result<?> post(String path, Map<String,Object> params,Object bodyValue, ErrorCodeEnum errorCodeEnum) {
        WebTestClient.ResponseSpec response=webTestClient.post().uri(uriBuilder ->
                {
                    uriBuilder.path(defaultPath+path);
                    if(params!=null&& !params.isEmpty()){
                        for(Map.Entry<String,Object> entry:params.entrySet()) {
                            uriBuilder.queryParam(entry.getKey(),entry.getValue());
                        }
                    }
                    return uriBuilder.build();
                })
                .bodyValue(bodyValue)
                .exchange();
        return checkResponse(response,errorCodeEnum);
    }

    public Result<?> post(String path, Map<String,Object> params, ErrorCodeEnum errorCodeEnum) {
        WebTestClient.ResponseSpec response=webTestClient.post().uri(uriBuilder ->
                {
                    uriBuilder.path(defaultPath+path);
                    if(params!=null&& !params.isEmpty()){
                        for(Map.Entry<String,Object> entry:params.entrySet()) {
                            uriBuilder.queryParam(entry.getKey(),entry.getValue());
                        }
                    }
                    return uriBuilder.build();
                })
                .exchange();
        return checkResponse(response,errorCodeEnum);
    }

    public Result<?> request(HttpMethod httpMethod, String path, Map<String,Object> params, Object bodyValue, ErrorCodeEnum errorCodeEnum) {
        WebTestClient.ResponseSpec response=webTestClient.method(httpMethod).uri(uriBuilder ->
                {
                    uriBuilder.path(defaultPath+path);
                    if(params!=null&& !params.isEmpty()){
                        for(Map.Entry<String,Object> entry:params.entrySet()) uriBuilder.queryParam(entry.getKey(),entry.getValue());
                    }
                    return uriBuilder.build();
                })
                .bodyValue(bodyValue)
                .exchange();
        return checkResponse(response,errorCodeEnum);
    }

    public Result<?> request(HttpMethod httpMethod, String path, Map<String,Object> params, ErrorCodeEnum errorCodeEnum) {
        WebTestClient.ResponseSpec response=webTestClient.method(httpMethod).uri(uriBuilder ->
                {
                    uriBuilder.path(defaultPath+path);
                    if(params!=null&& !params.isEmpty()){
                        for(Map.Entry<String,Object> entry:params.entrySet()) uriBuilder.queryParam(entry.getKey(),entry.getValue());
                    }
                    return uriBuilder.build();
                })
                .exchange();
        return checkResponse(response,errorCodeEnum);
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



}
