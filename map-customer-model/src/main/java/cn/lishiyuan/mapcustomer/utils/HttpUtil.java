package cn.lishiyuan.mapcustomer.utils;

import cn.lishiyuan.mapcustomer.exception.BizException;
import com.alibaba.fastjson2.JSON;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.Map;

@Slf4j
public class HttpUtil {

    final static HttpClient client;
    static{
        client = HttpClient.newBuilder().connectTimeout(Duration.of(30, ChronoUnit.SECONDS)).build();
    }

    public static <T> T getJSON(String url,Class<T> clazz){
        HttpRequest request = HttpRequest.newBuilder().GET().uri(URI.create(url)).timeout(Duration.of(60,ChronoUnit.SECONDS)).build();
        try {
            HttpResponse<String> httpResponse = client.send(request, HttpResponse.BodyHandlers.ofString());
            String body = httpResponse.body();
            return JSON.parseObject(body, clazz);
        } catch (IOException e) {
            throw new BizException("请求超时",e);
        } catch (InterruptedException e) {
            throw new BizException("请求错误",e);
        }
    }

    public static <T> T getJSON(String url, Map<String,String> headers, Class<T> clazz){
        HttpRequest.Builder builder = HttpRequest.newBuilder().GET().uri(URI.create(url)).timeout(Duration.of(60, ChronoUnit.SECONDS));
        if(headers != null){
            headers.forEach(builder::header);
        }
        HttpRequest request = builder.build();
        try {
            HttpResponse<String> httpResponse = client.send(request, HttpResponse.BodyHandlers.ofString());
            String body = httpResponse.body();
            return JSON.parseObject(body, clazz);
        } catch (IOException e) {
            throw new BizException("请求超时",e);
        } catch (InterruptedException e) {
            throw new BizException("请求错误",e);
        }
    }

    public static <T> T postJSON(String url,Object body, Map<String,String> headers, Class<T> clazz){
        HttpRequest.BodyPublisher bodyPublisher = HttpRequest.BodyPublishers.ofString(JSON.toJSONString(body));
        HttpRequest.Builder builder = HttpRequest.newBuilder().POST(bodyPublisher).uri(URI.create(url)).header("Content-Type","application/json").timeout(Duration.of(60, ChronoUnit.SECONDS));
        if(headers != null){
            headers.forEach(builder::header);
        }

        HttpRequest request = builder.build();
        try {
            HttpResponse<String> httpResponse = client.send(request, HttpResponse.BodyHandlers.ofString());
            return JSON.parseObject(httpResponse.body(), clazz);
        } catch (IOException e) {
            throw new BizException("请求超时",e);
        } catch (InterruptedException e) {
            throw new BizException("请求错误",e);
        }
    }

    public static <T> T postJSON(String url,Object body, Class<T> clazz){
        HttpRequest.BodyPublisher bodyPublisher = HttpRequest.BodyPublishers.ofString(JSON.toJSONString(body));
        HttpRequest request = HttpRequest.newBuilder().POST(bodyPublisher).uri(URI.create(url)).header("Content-Type", "application/json").timeout(Duration.of(60, ChronoUnit.SECONDS)).build();
        try {
            HttpResponse<String> httpResponse = client.send(request, HttpResponse.BodyHandlers.ofString());
            return JSON.parseObject(httpResponse.body(), clazz);
        } catch (IOException e) {
            throw new BizException("请求超时",e);
        } catch (InterruptedException e) {
            throw new BizException("请求错误",e);
        }
    }


}
