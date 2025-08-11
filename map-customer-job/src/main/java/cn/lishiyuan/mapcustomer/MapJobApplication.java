package cn.lishiyuan.mapcustomer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 必须单机，不然会有分布式并发问题
 */
@EnableScheduling
@SpringBootApplication
public class MapJobApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext run = SpringApplication.run(MapJobApplication.class, args);
    }
}