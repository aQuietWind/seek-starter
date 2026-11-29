package seek.starter.starter.web.jwt.starter.core;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import seek.starter.starter.db.redis.starter.core.RedisTemplate;
import seek.starter.starter.support.config.object.web.jwt.JWTRoleData;
import seek.starter.starter.support.config.object.common.common.object.exception.BizException;
import seek.starter.starter.support.config.object.common.common.object.exception.ErrorCodeEnum;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import lombok.extern.slf4j.Slf4j;
import seek.starter.starter.web.jwt.starter.config.PropertiesConfig;
import seek.starter.starter.web.jwt.starter.util.SecretKeyUtil;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class JWTTemplate {
    public static final String IdName="tokenId";
    private final ConcurrentHashMap<String,SecretKey> secretKeys=new ConcurrentHashMap<>();
    private final PropertiesConfig propertiesConfig;
    private final SecretKeyStore secretKeyStore;
    private final String tokenHeaderSeparator;
    @Autowired
    public JWTTemplate(PropertiesConfig propertiesConfig,SecretKeyStore secretKeyStore){
        this.propertiesConfig=propertiesConfig;
        this.secretKeyStore=secretKeyStore;
        tokenHeaderSeparator=propertiesConfig.getJwtGlobalData().getTokenHeaderSeparator();
    }
    //获取密钥
    private SecretKey getSecretKey(String roleName,int version){
        return secretKeyStore.getSecretKeyByVersion(roleName,version);
    }
    //生成令牌的方法
    public String obtainJwt(Object tokenId,String roleName){
        JWTRoleData jwtRoleData=propertiesConfig.getJwtRolesMap().get(roleName);
        if (jwtRoleData==null) throw new BizException(ErrorCodeEnum.DATA_IS_EMPTY);
        SecretKeyStore.SecretKeyData keyData=secretKeyStore.getUseNow(jwtRoleData.getRoleName());
        String originToken=Jwts.builder()                  //通过链式编程生成字符串令牌
                .claims(Map.of(IdName,tokenId))                    //设置Payload载荷数据
                .subject(jwtRoleData.getSubject())                  //设置主题，id，或者权限等等重要标识
                .issuedAt(new Date())               //设置签发时间
                .expiration(new Date(System.currentTimeMillis()+jwtRoleData.getTokenDurationMillis()))             //设置最终有效期
                .signWith(keyData.getSecretKey())                      //设置该令牌密钥，自动识别HS256算法
                .compact();                         //根据上述设置生成一个令牌字符串
        return tokenPrefix(jwtRoleData.getRoleName(),keyData.getVersion(),originToken);
    }

    private String tokenPrefix(String roleName,int version,String originToken){
        //拼接加工token
        return roleName+tokenHeaderSeparator+version+tokenHeaderSeparator+originToken;
    }

    //解析并获取令牌内容的方法
    public Long jwtCheck(String token,String roleName,int version){
        //开启解析器建立
        return (Long) Jwts.parser()
                //设置解析的密钥
                .verifyWith(getSecretKey(roleName,version))
                //根据上述建立一个解析器
                .build()
                //通过解析器获取指定令牌的破解版
                .parseSignedClaims(token)
                .getPayload().get(IdName);       //返回载荷存储的id
    }


    public TokenResult jwtCheckByList(String token){
        //分割token,并且赋值
        String[] body=token.split(propertiesConfig.getJwtGlobalData().getTokenHeaderSeparator(),3);
        //头标
        String headerSign=body[0];
        //版本号
        int version=Integer.getInteger(body[1]);
        //原先的token
        token=body[2];
        //查找对应的secretKey进行解析
        Long tokenId= jwtCheck(token, propertiesConfig.getRoleNames().get(headerSign),version);
        //返回完整结果
        return new TokenResult(tokenId,headerSign,version);
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TokenResult {
        private Long tokenId;
        private String roleName;
        private int version;
    }






















}
