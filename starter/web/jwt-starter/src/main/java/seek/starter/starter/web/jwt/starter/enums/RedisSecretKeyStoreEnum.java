package seek.starter.starter.web.jwt.starter.enums;

public class RedisSecretKeyStoreEnum {

    public final static Integer StoreMax=10;
    public final static Long SyncMillis=180*60*1000L;
    //更新检查毫秒数
    public final static Long updateCheckMillis=240*60*1000L;
    //七天一换
    public final static Long updateCooldownMillis=7*24*60*60*1000L;

    public final static String Current_Size="currentSize";
    public final static String Current_Version="currentVersion";
    public final static String Next_Update_Time="nextUpdateTime";
}
