package seek.starter.starter.web.jwt.starter.core;


import seek.starter.starter.db.redis.starter.core.RedisZsetTemplate;
import seek.starter.starter.support.config.object.common.common.object.exception.BizException;
import seek.starter.starter.support.config.object.common.common.object.exception.ErrorCodeEnum;
import seek.starter.starter.db.redis.starter.util.RedisScriptUtil;
import seek.starter.starter.db.redis.starter.core.RedisTemplate;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import seek.starter.starter.web.jwt.starter.config.PropertiesConfig;
import seek.starter.starter.web.jwt.starter.support.JWTTemplate;

import java.util.List;

public class TokenTemplate {
    private final RedisTemplate redisTemplate;
    private final JWTTemplate jwtTemplate;
    private final PropertiesConfig propertiesConfig;
    private final RedisZsetTemplate redisZsetTemplate;
    private final DefaultRedisScript<Boolean> tokenAddScript= RedisScriptUtil.luaQuickInit("lua/token_add.lua");
    @Autowired
    public TokenTemplate(RedisTemplate redisTemplate, JWTTemplate jwtTemplate, PropertiesConfig propertiesConfig
            ,RedisZsetTemplate redisZsetTemplate) {
        this.redisTemplate = redisTemplate;
        this.jwtTemplate = jwtTemplate;
        this.propertiesConfig = propertiesConfig;
        this.redisZsetTemplate = redisZsetTemplate;
    }

    //统一获取token
    private String createToken(Long tokenId, String roleName) {
        if (tokenId==null) throw new BizException(ErrorCodeEnum.DATA_IS_EMPTY);
        //登录校验成功，生成JWT Token
        return jwtTemplate.obtainJwt(tokenId,roleName);
    }

    //获取token并且放在Cookie上一同返回
    private void putTokenCookieOnResponse(String token
            , HttpServletResponse response){
        // 构建Servlet Cookie
        Cookie cookie = new Cookie(propertiesConfig.getJwtGlobalData().getRequestHeaderTokenName(), token);
        cookie.setHttpOnly(true);
        //生产环境改为true
        cookie.setSecure(false);
        cookie.setPath("/");
        cookie.setMaxAge((int) (propertiesConfig.getTokenExpireMillis() /1000));
        response.addCookie(cookie);
    }

    //记录token
    private void recordToken(String roleName,Long tokenId,String token){
        redisTemplate.doScript(tokenAddScript         //执行脚本
                , List.of(propertiesConfig.getTokenStore().getRedisKey(roleName+":"+tokenId))       //KEYS参数
                ,""+propertiesConfig.getJwtGlobalData().getMaxStore(),token, ""+ System.currentTimeMillis());     //ARGV参数
    }

    //统一进行token的获取与Redis存储
    //发放登录信息
    public String getAndRecordToken(Long tokenId, HttpServletResponse response,String roleName){
        //获取token，并且放在请求头上
        String token= createToken(tokenId,roleName);
        // 构建Servlet Cookie
        putTokenCookieOnResponse(token,response);
        //存储token于Redis
        recordToken(roleName,tokenId,token);
        return token;
    }

    //检查token
    public JWTTemplate.TokenResult checkToken(String token){
        System.err.println(11111);
        if (token==null) throw new BizException(ErrorCodeEnum.UNAUTHORIZED);
        JWTTemplate.TokenResult result=jwtTemplate.jwtCheckByList(token);
        System.err.println(11111);
        if (result==null) throw new BizException(ErrorCodeEnum.UNAUTHORIZED);
        System.err.println(11111);
        //检验redis是否存在该token
        if(redisZsetTemplate.getByScore(propertiesConfig.getTokenStore(),
                result.getRoleName()+":"+result.getTokenId()
                ,token) ==null){
            System.err.println(11111);
            throw new BizException(ErrorCodeEnum.UNAUTHORIZED);
        }
        System.err.println(11111);
        return result;
    }


}
