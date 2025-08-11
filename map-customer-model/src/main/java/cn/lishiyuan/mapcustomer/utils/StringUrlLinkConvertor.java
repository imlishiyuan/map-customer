package cn.lishiyuan.mapcustomer.utils;

import cn.idev.excel.converters.Converter;
import cn.idev.excel.enums.CellDataTypeEnum;
import cn.idev.excel.metadata.GlobalConfiguration;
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
public class StringUrlLinkConvertor implements Converter<String> {

    @Override
    public Class<?> supportJavaTypeKey() {
        return String.class;
    }

    @Override
    public WriteCellData<?> convertToExcelData(String value, ExcelContentProperty contentProperty,
                                               GlobalConfiguration globalConfiguration) {



        WriteCellData<Object> objectWriteCellData = new WriteCellData<>(CellDataTypeEnum.STRING);

        if(StringUtils.isNotBlank(value) && !Objects.equals("[]",value)){
            // 图片链接
            String[] urls = value.split(",");
            String richText = Arrays.stream(urls).collect(Collectors.joining("\n"));
            objectWriteCellData.setStringValue(richText);
        }


        return objectWriteCellData;
    }


}
