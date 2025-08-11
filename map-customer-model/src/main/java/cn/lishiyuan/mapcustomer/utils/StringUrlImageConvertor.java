package cn.lishiyuan.mapcustomer.utils;

import cn.idev.excel.converters.Converter;
import cn.idev.excel.enums.CellDataTypeEnum;
import cn.idev.excel.metadata.GlobalConfiguration;
import cn.idev.excel.metadata.data.HyperlinkData;
import cn.idev.excel.metadata.data.ImageData;
import cn.idev.excel.metadata.data.RichTextStringData;
import cn.idev.excel.metadata.data.WriteCellData;
import cn.idev.excel.metadata.property.ExcelContentProperty;
import cn.idev.excel.util.IoUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


@Slf4j
public class StringUrlImageConvertor implements Converter<String> {

    public static int urlConnectTimeout = 1000;
    public static int urlReadTimeout = 5000;

    @Override
    public Class<?> supportJavaTypeKey() {
        return String.class;
    }

    @Override
    public WriteCellData<?> convertToExcelData(String value, ExcelContentProperty contentProperty,
                                               GlobalConfiguration globalConfiguration) {
        WriteCellData<Object> objectWriteCellData = new WriteCellData<>(CellDataTypeEnum.EMPTY);
        if(StringUtils.isNotBlank(value) && !Objects.equals("[]",value)){
            // 图片链接
            String[] urls = value.split(",");

            List<ImageData> imageDataList = new ArrayList<>();

            for (String url : urls) {
                InputStream inputStream = null;
                try {
                    URL link = new URL(url);
                    URLConnection urlConnection = link.openConnection();
                    urlConnection.setConnectTimeout(urlConnectTimeout);
                    urlConnection.setReadTimeout(urlReadTimeout);
                    inputStream = urlConnection.getInputStream();
                    byte[] bytes = IoUtils.toByteArray(inputStream);
                    ImageData imageData = new ImageData();
                    imageData.setImage(bytes);
                    imageDataList.add(imageData);
                } catch (MalformedURLException e) {
                    log.info("格式错误={}",e.getMessage());
                } catch (IOException e) {
                    log.info("IO异常={}",e.getMessage());
                } finally {
                    if (inputStream != null) {
                        try {
                            inputStream.close();
                        }catch (IOException e){
                            log.info("关闭图片流异常={}",e.getMessage());
                        }
                    }
                }
            }
            objectWriteCellData.setImageDataList(imageDataList);
        }


        return objectWriteCellData;
    }
}
