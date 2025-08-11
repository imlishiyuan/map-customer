package cn.lishiyuan.mapcustomer.utils;

import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

public class RedisKeyBuilder {
    private static final String SEPARATOR = ":";
    private static final String TOKEN_KEY = "api:token";
    private static final String AK_TOKEN_KEY = "api:ak:token";

    private static final String TEMP_AK_COUNT_KEY = "temp_ak_count_key";

    public static String buildRedisKey(String prefix, Object ... tokens) {
        if (StringUtils.isBlank(prefix)){
            throw new IllegalArgumentException("prefix is blank");
        }
        StringBuilder sb = new StringBuilder(prefix);
        if (Objects.nonNull(tokens)){
            for (Object token : tokens) {
                sb.append(SEPARATOR).append(token);
            }
        }
        return sb.toString();
    }

    public static String buildToken(String token){
        return buildRedisKey(TOKEN_KEY, token);
    }

    public static String buildAkToken(String ak){
        return buildRedisKey(AK_TOKEN_KEY, ak);
    }

    public static String buildTempAkCount(){
        return buildRedisKey(TEMP_AK_COUNT_KEY);
    }

}
