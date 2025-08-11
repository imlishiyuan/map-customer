package cn.lishiyuan.mapcustomer.utils;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;
import java.util.Objects;


public class HttpUtils {
    private static final String TOKEN = "token";

    // 获取Request
    public static HttpServletRequest getRequest() {
        return ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
    }

    public static String getToken(HttpServletRequest request){
        String token = null;
        Cookie[] cookies = request.getCookies();
        // 从cookie中获取token
        if(Objects.nonNull(cookies) && cookies.length >0){
            Cookie tokenCookie = Arrays.stream(cookies).filter(cookie -> TOKEN.equals(cookie.getName())).findAny().orElse(null);
            if(Objects.nonNull(tokenCookie) && StringUtils.isNoneBlank(tokenCookie.getValue())){
                token = tokenCookie.getValue();
            }
        }
        // 从header中获取token
        if(StringUtils.isBlank(token)){
            token = request.getHeader(TOKEN);
        }

        // 从请求参数中获取token
        if (StringUtils.isBlank(token)){
            token = request.getParameter(TOKEN);
        }
        return token;
    }

    // 获取 response
    public static HttpServletResponse getResponse() {
        return ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getResponse();
    }

    public static String getToken() {
        return getToken(getRequest());
    }

    public static void setToken(String token) {
        getResponse().setHeader(TOKEN, token);
    }

    public static void addCookie(String name,String value) {
        HttpServletRequest request = getRequest();
        Cookie cookie = new Cookie(name, value);
        String contextPath = request.getContextPath();
        String cookiePath = StringUtils.isNotBlank(contextPath) ? contextPath : "/";
        cookie.setPath(cookiePath);
        cookie.setMaxAge(0);
        cookie.setSecure(request.isSecure());
        getResponse().addCookie(cookie);
    }

    public static void removeCookie(String name) {
        HttpServletRequest request = getRequest();
        Cookie cookie = new Cookie(name, null);
        String contextPath = request.getContextPath();
        String cookiePath = StringUtils.isNotBlank(contextPath) ? contextPath : "/";
        cookie.setPath(cookiePath);
        cookie.setMaxAge(0);
        cookie.setSecure(request.isSecure());
        getResponse().addCookie(cookie);
    }

    /***
     * 获取客户端IP地址;这里通过了Nginx获取;X-Real-IP;COPY的
     */
    public static String getClientIP() {
        HttpServletRequest request = getRequest();
        String ip = request.getHeader("X-Real-IP");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Forwarded-For");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

}
