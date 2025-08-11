package cn.lishiyuan.mapcustomer.utils;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Slf4j
public class WeiboContentSpider implements ContentSpider{


    private static final Pattern pattern = Pattern.compile("<.*?>");

    private static final HttpClient client = HttpClient.newHttpClient();


    @Override
    public Info parse(String targetId) {
        // 获取目标微博用户前10条微博内容
        log.info("parse weibo content for targetId: {}",targetId);
        Info info = new Info();
        getBaseInfo(targetId,info);
        getTimeline(targetId,info);
        return info;
    }


    private String buildBaseUrl(String targetId){
        return String.format("https://m.weibo.cn/api/container/getIndex?type=uid&value=%s&containerid=100505%s",targetId,targetId);
    }

    private void getBaseInfo(String targetId, Info info){
        HttpRequest request = HttpRequest.newBuilder().GET().uri(URI.create(buildBaseUrl(targetId))).build();
        try {
            HttpResponse<String> httpResponse = client.send(request, HttpResponse.BodyHandlers.ofString());
            String body = httpResponse.body();
            log.info("get base info for targetId: {}, body: {}",targetId,body);
            JSONObject jsonObject = JSON.parseObject(body);
            if(jsonObject.getInteger("ok").equals(1)){
                JSONObject userInfo = jsonObject.getJSONObject("data").getJSONObject("userInfo");

                // 上传到七牛云
                String url = userInfo.getString("avatar_hd");
                HttpRequest fileDownload = HttpRequest.newBuilder().GET().uri(URI.create(url)).build();
                HttpResponse<InputStream> response = client.send(fileDownload, HttpResponse.BodyHandlers.ofInputStream());
                byte[] bytes = response.body().readAllBytes();
                // 获取文件扩展名
                String fileName = url.substring(url.lastIndexOf(".") + 1);
                String uuid = IdGenerator.uuid();
                String imageUrl = QiniuUitls.upload(bytes, uuid + "." + fileName);

                info.setAvatar(imageUrl);
                info.setName(userInfo.getString("screen_name"));
                info.setDescription(userInfo.getString("description"));
            }
        }catch (Exception e) {
            log.error("get base info for targetId: {}, error: {}", targetId, e.getMessage());
        }
    }


    private String buildTimelineUrl(String targetId){
        return String.format("https://m.weibo.cn/api/container/getIndex?type=uid&value=%s&containerid=107603%s",targetId,targetId);
    }

    private void getTimeline(String targetId, Info info){
        HttpRequest request = HttpRequest.newBuilder().GET().uri(URI.create(buildTimelineUrl(targetId))).build();
        try {
            HttpResponse<String> httpResponse = client.send(request, HttpResponse.BodyHandlers.ofString());
            String body = httpResponse.body();
            log.info("get timeline for targetId: {}, body: {}",targetId,body);
            JSONObject jsonObject = JSON.parseObject(body);
            if(jsonObject.getInteger("ok").equals(1)){
                List<JSONObject> cards = jsonObject.getJSONObject("data").getJSONArray("cards").toJavaList(JSONObject.class);
                List<Content> contents = info.getContents();
                if(CollectionUtils.isEmpty(contents)){
                    contents = new ArrayList<>(cards.size());
                    info.setContents(contents);
                }
                for (JSONObject card : cards) {
                    if(card.getString("card_type").equals("9")){
                        JSONObject mblog = card.getJSONObject("mblog");
                        Content content = new Content();
                        // 如果不是文字与图片同时不为空则跳过
                        if(StringUtils.isBlank(mblog.getString("text")) || CollectionUtils.isEmpty(mblog.getJSONArray("pics"))){
                            continue;
                        }
                        // 定义正则表达式模式，匹配HTML标签
                        // 创建Matcher对象
                        String text = mblog.getString("text");
                        if(StringUtils.isNotBlank(text)){
                            Matcher matcher = pattern.matcher(text);
                            // 替换所有匹配的标签为空字符串
                            String textWithoutHtml = matcher.replaceAll("");
                            content.setContent(textWithoutHtml);
                        }
                        JSONArray pics = mblog.getJSONArray("pics");
                        if(!CollectionUtils.isEmpty(pics)){
                            List<String> images = new ArrayList<>(pics.size());
                            for (int i = 0; i < pics.size(); i++) {
                                JSONObject pic = pics.getJSONObject(i);
                                // 获取大图
//                                String largeUrl = pic.getJSONObject("large").getString("url");
                                // 上传到七牛云
                                String url = pic.getString("url");
                                HttpRequest fileDownload = HttpRequest.newBuilder().GET().uri(URI.create(url)).build();
                                HttpResponse<InputStream> response = client.send(fileDownload, HttpResponse.BodyHandlers.ofInputStream());
                                byte[] bytes = response.body().readAllBytes();
                                // 获取文件扩展名
                                String fileName = url.substring(url.lastIndexOf(".") + 1);
                                String uuid = IdGenerator.uuid();
                                String imageUrl = QiniuUitls.upload(bytes, uuid + "." + fileName);
                                images.add(imageUrl);
                            }
                            content.setImages(images);
                        }
                        contents.add(content);
                    }
                }
            }
        }catch (Exception e){
            log.error("get timeline for targetId: {}, error: {}",targetId,e.getMessage());
        }

    }

}
