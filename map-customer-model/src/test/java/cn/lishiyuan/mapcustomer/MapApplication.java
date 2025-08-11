package cn.lishiyuan.mapcustomer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class MapApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext run = SpringApplication.run(MapApplication.class, args);
    }

}