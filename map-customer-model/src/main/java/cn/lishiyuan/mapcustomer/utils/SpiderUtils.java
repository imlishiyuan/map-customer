package cn.lishiyuan.mapcustomer.utils;

import cn.lishiyuan.mapcustomer.exception.BizException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

@Component
@Slf4j
public class SpiderUtils{

    @Autowired
    private Map<String,ContentSpider> contentSpiderMap;

    // 抓取
    public ContentSpider.Info parse(String platform, String targetId) {
        ContentSpider contentSpider = contentSpiderMap.get(platform + "ContentSpider");
        if(Objects.isNull(contentSpider)){
            log.error("no content spider for platform: {}",platform);
            throw new BizException("no content spider for platform: " + platform);
        }
        return contentSpider.parse(targetId);
    }
}
