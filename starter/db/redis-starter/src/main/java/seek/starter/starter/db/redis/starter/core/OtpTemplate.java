package seek.starter.starter.db.redis.starter.core;


import seek.starter.starter.support.config.object.common.common.object.exception.BizException;
import seek.starter.starter.support.config.object.common.common.object.exception.ErrorCodeEnum;
import seek.starter.starter.support.config.object.db.redis.RedisKeyData;

import java.util.concurrent.ThreadLocalRandom;

public class OtpTemplate {
    public static final int DEFAULT_OTP_NUMBER =6;
    private final RedisTemplate redisTemplate;
    public OtpTemplate(RedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public static String generateOtp(int n){
        StringBuilder otp = new StringBuilder();
        for (int i = 0; i < n; i++) {
            //添加一位随机数字
            otp.append(ThreadLocalRandom.current().nextInt(10));
        }
        return otp.toString();
    }

    //生成验证码并且写入redis中
    public String generateOtpAndRecordWithDefault(RedisKeyData key, Object id){
        return generateOtpAndRecord(key,id, DEFAULT_OTP_NUMBER);
    }

    //生成验证码并且写入redis中
    public String generateOtpAndRecord(RedisKeyData key, Object id, int n){
        String otp= generateOtp(n);
        //写入redis并且判断是否已有验证码
        if (!redisTemplate.trySetStringWithExpire(key, id, otp))throw new BizException(ErrorCodeEnum.OTP_SURVIVE);
        return otp;
    }

    public void checkOtp(RedisKeyData key, Object id, String otp){
        //获取redis的验证码
        String originOtp=redisTemplate.getString(key,id);
        //检验验证码
        if ( originOtp== null) throw new BizException(ErrorCodeEnum.OTP_NOT_SURVIVE);
        if (!originOtp.equals(otp)) throw new BizException(ErrorCodeEnum.OTP_NOT_SAME);
        redisTemplate.delete(key,id);
    }
}
