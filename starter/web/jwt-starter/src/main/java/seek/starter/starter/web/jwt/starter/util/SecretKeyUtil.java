package seek.starter.starter.web.jwt.starter.util;

import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

public class SecretKeyUtil {

    public static SecretKey createSecretKey(String secretKey){
        //根据字符串密钥来生成HS256形式的密钥
        return Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }
}
