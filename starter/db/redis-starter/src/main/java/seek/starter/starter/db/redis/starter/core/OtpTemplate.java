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

    public static String generateOPT(int n){
        StringBuilder opt = new StringBuilder();
        for (int i = 0; i < n; i++) {
            //添加一位随机数字
            opt.append(ThreadLocalRandom.current().nextInt(10));
        }
        return opt.toString();
    }

    //生成验证码并且写入redis中
    public String generateOPTAndRecordWithDefault(RedisKeyData key,Object id){
        return generateOPTAndRecord(key,id, DEFAULT_OTP_NUMBER);
    }

    //生成验证码并且写入redis中
    public String generateOPTAndRecord(RedisKeyData key,Object id, int n){
        String opt=generateOPT(n);
        //写入redis并且判断是否已有验证码
        if (!redisTemplate.trySetStringWithExpire(key, id, opt))throw new BizException(ErrorCodeEnum.OTP_SURVIVE);
        return opt;
    }

    public void checkOPT(RedisKeyData key,Object id, String opt){
        //获取redis的验证码
        String originOpt=redisTemplate.getString(key,id);
        //检验验证码
        if ( originOpt== null) throw new BizException(ErrorCodeEnum.OTP_NOT_SURVIVE);
        if (!originOpt.equals(opt)) throw new BizException(ErrorCodeEnum.OTP_NOT_SAME);
        redisTemplate.delete(key,id);
    }
}
