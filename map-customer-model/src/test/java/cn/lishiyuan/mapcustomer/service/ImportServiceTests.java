package cn.lishiyuan.mapcustomer.service;

import cn.lishiyuan.mapcustomer.MapApplication;
import cn.lishiyuan.mapcustomer.domain.amap.SearchRequest;
import cn.lishiyuan.mapcustomer.domain.amap.SearchResponse;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.File;
import java.util.ArrayList;

@SpringBootTest(classes = {MapApplication.class})
public class ImportServiceTests {
    @Resource
    private ImportService importService;
    @Resource
    private AmapAccessor amapAccessor;

    @Test
    public void testAddress(){
        File file = new File("C:\\Users\\lee\\Downloads\\AMap_adcode_citycode\\AMap_adcode_citycode.xlsx");
        importService.importAmapAddress(file);
    }

    @Test
    public void testPoi(){
        File file = new File("C:\\Users\\lee\\Downloads\\Amap_poicode\\poi.xlsx");
        importService.importAmapPoi(file);
    }

    @Test
    public void testSearchPoi(){
        SearchRequest searchRequest = new SearchRequest();
        searchRequest.setCity("331126");
        searchRequest.setTypes("050100");
        searchRequest.setKeywords("美食");
        searchRequest.setExtensions("all");
        searchRequest.setPage(1);
        searchRequest.setOffset(25);
        SearchResponse searchResponse = amapAccessor.poi(searchRequest);
        System.out.println(searchResponse);
    }


}
