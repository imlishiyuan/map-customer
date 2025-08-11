package cn.lishiyuan.mapcustomer.domain.amap;

import com.alibaba.fastjson2.annotation.JSONField;
import lombok.Data;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.StringJoiner;

/**
 * 高德地图POI高级搜索请求参数封装类
 * 文档参考：https://lbs.amap.com/api/webservice/guide/api-advanced/search :cite[7]
 */
@Data
public class SearchRequest {
    @JSONField(name = "key")
    private String key;          // 必填，用户唯一标识（需在高德控制台申请）
    @JSONField(name = "keywords")
    private String keywords;     // 关键字（如“充电站|酒店”）
    @JSONField(name = "types")
    private String types;        // POI分类（如“011100”表示充电站）
    @JSONField(name = "city")
    private String city;         // 城市编码/名称（如“010”或“北京”）
    @JSONField(name = "offset")
    private Integer offset = 25; // 每页记录数（默认20，最大50）
    @JSONField(name = "page")
    private Integer page = 1;    // 当前页码
    // base | all
    @JSONField(name = "extensions")
    private String extensions = "base"; // 返回结果控制（base/all）

    /**
     * 构建请求URL参数（兼容空值）
     */
    public String buildParams() {
        StringJoiner joiner = new StringJoiner("&");

        // 必填参数 key
        joiner.add(encodeParam("key", key));

        // 限制城市
        joiner.add(encodeParam("citylimit","true"));

        // 可选参数（过滤空值）
        addIfNotNull(joiner, "keywords", keywords);
        addIfNotNull(joiner, "types", types);
        addIfNotNull(joiner, "city", city);

        // 数值型参数（必有默认值）
        joiner.add(encodeParam("offset", String.valueOf(offset)));
        joiner.add(encodeParam("page", String.valueOf(page)));
        joiner.add(encodeParam("extensions", extensions));

        return joiner.toString();
    }

    /**
     * 添加非空参数到 StringJoiner
     */
    private void addIfNotNull(StringJoiner joiner, String key, String value) {
        if (value != null && !value.isEmpty()) {
            joiner.add(encodeParam(key, value));
        }
    }

    /**
     * 对参数进行 URL 编码
     */
    private String encodeParam(String key, String value) {
        return key + "=" + URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}