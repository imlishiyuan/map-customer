package cn.lishiyuan.mapcustomer.utils;

import java.util.regex.Pattern;

public class StringUtil {

    private final static Pattern PHONE_PATTERN = Pattern.compile("^1[34578]\\d{9}$");
    // 文件的http与https存在跨域问题，所以不再校验协议
    private final static Pattern HTTP_PATTERN = Pattern.compile("^//[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}(\\/\\S*)?$");

    private final static Pattern EMAIL_PATTERN = Pattern.compile("^[\\w\\.-]+@[a-zA-Z\\d\\.-]+\\.[a-zA-Z]{2,}$");

    public static boolean isPhone(String phone){
        if(phone == null){
            return false;
        }
        return PHONE_PATTERN.matcher(phone).matches();
    }

    public static boolean isEmail(String email){
        if(email == null){
            return false;
        }
        return EMAIL_PATTERN.matcher(email).matches();
    }

    public static boolean isHttp(String httpUrl){
        if(httpUrl == null){
            return false;
        }
        return HTTP_PATTERN.matcher(httpUrl).matches();
    }

    public static String randomPhone(){
        // 随机生成一个16开头的11位电话号码
        return "16" + (int)(Math.random() * 1000000000);
    }

    public static String generateAk(){
        return "ak-" + IdGenerator.uuid();
    }

    public static String generateTempAk(){
        return "temp-" + IdGenerator.uuid();
    }

}
