package cn.lishiyuan.mapcustomer.config.amap;


import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Data
@Configuration
@ConfigurationProperties("cn.lishiyuan.mapcustomer.amap")
public class AMapProperties {
    private String accessKey;

}
