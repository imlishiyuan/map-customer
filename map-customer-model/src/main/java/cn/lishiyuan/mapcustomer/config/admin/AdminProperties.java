package cn.lishiyuan.mapcustomer.config.admin;


import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties("cn.lishiyuan.mapcustomer.admin")
public class AdminProperties {
    private String superAk;
}
