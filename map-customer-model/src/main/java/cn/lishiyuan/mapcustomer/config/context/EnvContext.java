package cn.lishiyuan.mapcustomer.config.context;

import com.alibaba.ttl.TransmittableThreadLocal;
import lombok.Data;

import java.util.Map;

@Data
public class EnvContext {

    public final static String ROLE = "role";

    public final static String APPID = "app-id";

    public final static String MCHID = "mch-id";

    public final static String PAY_NOTICE = "pay-notice";

    public final static String RECHARGE_NOTICE = "recharge-notice";

    public final static String WITHDRAW_NOTICE = "withdraw-notice";

    public final static String REFUND_NOTICE = "refund-notice";

    public final static String PLATFORM = "platform";

    public final static String TARGET_ROLE = "target-role";

    public final static String PROFILE = "profile";


    public static final TransmittableThreadLocal<EnvContext> ENV = new TransmittableThreadLocal<>();

    private Map<String, String> cache;

    public static EnvContext env(){
        return ENV.get();
    }

    public EnvContext(Map<String, String> cache) {
        this.cache = cache;
    }

    public String getEnv(String key){
        return cache.get(key);
    }

    public void setEnv(String key, String value){
        cache.put(key, value);
    }

    public boolean isDev(){
        return getEnv(PROFILE).equals("dev");
    }

    public boolean isTest(){
        return getEnv(PROFILE).equals("test");
    }

    public boolean isProd(){
        return getEnv(PROFILE).equals("prod");
    }

}
