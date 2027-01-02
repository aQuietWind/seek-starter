package seek.starter.starter.web.web.test.starter.core;


import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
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
                        for(Map.Entry<String,Object> entry:params.entrySet()) uriBuilder.queryParam(entry.getKey(),entry.getValue());
                    }
                    return uriBuilder.build();
                })
                .bodyValue(bodyValue)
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




    public Result<?> checkResponse(WebTestClient.ResponseSpec response,ErrorCodeEnum errorCodeEnum) {
        Result<?> result= response.returnResult(Result.class).getResponseBody().blockFirst();
        //校验是否合规抛错
        if (errorCodeEnum!=null){
            response.expectBody(Result.class);
            response.expectStatus().isEqualTo(errorCodeEnum.getHttpStatus());
            if (result==null){
                log.error("请求返回数据为空,未得到期望数据");
                throw new BizException(ErrorCodeEnum.DATA_NOT_FOUND,"请求返回数据为空,未得到期望数据");
            }
            if (result.getCode()!= errorCodeEnum.getCode()){
                log.error("期望:{},但得到:{}",errorCodeEnum.getCode(),result);
                throw new BizException(ErrorCodeEnum.ERROR_USE,"期望:"+errorCodeEnum.getCode()+",但得到:"+result);
            }
        }
        response.expectStatus().isEqualTo(HttpStatus.OK);
        return result;
    }



}
