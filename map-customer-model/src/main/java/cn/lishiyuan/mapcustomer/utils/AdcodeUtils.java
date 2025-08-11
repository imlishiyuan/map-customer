package cn.lishiyuan.mapcustomer.utils;

public class AdcodeUtils {

    /**
     * 从adcode解析省级代码
     */
    public static String getProvinceCode(String adcode) {
        if (adcode == null || adcode.length() < 2) return null;
        return adcode.substring(0, 2) + "0000";
    }

    /**
     * 从adcode解析市级代码
     */
    public static String getCityCode(String adcode) {
        if (adcode == null || adcode.length() < 4) return null;
        return adcode.substring(0, 4) + "00";
    }

    /**
     * 判断是否省级adcode
     */
    public static boolean isProvinceLevel(String adcode) {
        return adcode != null && adcode.endsWith("0000");
    }

    /**
     * 判断是否市级adcode
     */
    public static boolean isCityLevel(String adcode) {
        return adcode != null && !adcode.endsWith("0000") && adcode.endsWith("00");
    }

    /**
     * 判断是否区县级adcode
     */
    public static boolean isDistrictLevel(String adcode) {
        return adcode != null && !adcode.endsWith("00");
    }

    /**
     * 获取adcode级别
     */
    public static int getAdcodeLevel(String adcode) {
        if (isProvinceLevel(adcode)) return 1;
        if (isCityLevel(adcode)) return 2;
        if (isDistrictLevel(adcode)) return 3;
        return 0;
    }
}
