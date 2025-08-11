package cn.lishiyuan.mapcustomer.utils;


import cn.idev.excel.FastExcel;
import cn.lishiyuan.mapcustomer.domain.amap.ExcelPoi;
import cn.lishiyuan.mapcustomer.service.AmapAccessor;
import com.alibaba.fastjson2.JSON;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class FileParseTests {
    @Test
    public void testUpload() {
        File tempFile = null;
        try {
            tempFile = File.createTempFile(IdGenerator.uuid(),".tmp");
        }catch (Exception e){
            e.printStackTrace();
        }
        File file = new File("C:\\Users\\lee\\Downloads\\qrcode.png");
        String upload = QiniuUitls.upload(file, "poi-excel/" + IdGenerator.uuid() + ".png");
        System.out.println(upload);
    }

    @Test
    public void testWriteExcel() throws IOException {
        // data
        byte[] bytes = Files.readAllBytes(Paths.get("C:\\Users\\lee\\Desktop\\data.json"));
        List<ExcelPoi> excelPois = JSON.parseArray(bytes, ExcelPoi.class);
        String prefix = IdGenerator.uuid();
        String suffix = ".xlsx";

        File xlsxFile = new File("C:\\Users\\lee\\Desktop\\" + prefix + suffix);
        // 。
        FastExcel.write(xlsxFile).sheet(0).head(ExcelPoi.class).doWrite(excelPois);

        System.out.println("表格已写入");
    }
}
