package cn.lishiyuan.mapcustomer.utils;

import lombok.Data;

import java.util.List;

public interface ContentSpider {

    // 抓取
    Info parse(String targetId);

    @Data
    public static class Content {
        private String content;
        private List<String> images;
    }

    @Data
    public static class Info {
        private String name;
        private String avatar;
        private String description;
        private List<Content> contents;
    }
}
