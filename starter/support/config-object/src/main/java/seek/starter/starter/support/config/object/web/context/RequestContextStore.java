package seek.starter.starter.support.config.object.web.context;


public class RequestContextStore {
    public static ThreadLocal<RequestContext> threadLocal = new ThreadLocal<>();

    public static RequestContext get() {
        return threadLocal.get();       //获取数据
    }
    public static void set(RequestContext context) {       //Token是手写的辅助类
        threadLocal.set(context);         //设置该线程的存储数据
    }
    public static void remove() {
        threadLocal.remove();           //删除该实例的数据，方便下次set
    }
}
