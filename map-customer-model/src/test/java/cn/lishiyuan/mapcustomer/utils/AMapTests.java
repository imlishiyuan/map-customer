package cn.lishiyuan.mapcustomer.utils;


import cn.lishiyuan.mapcustomer.MapApplication;
import cn.lishiyuan.mapcustomer.service.AmapAccessor;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;


@SpringBootTest(classes = {MapApplication.class})
public class AMapTests {

    @Resource
    private AmapAccessor amapAccessor;

    @Test
    public void testPoi() {
        
    }
}
