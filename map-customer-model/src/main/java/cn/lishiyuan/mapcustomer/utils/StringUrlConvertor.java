package cn.lishiyuan.mapcustomer.utils;

import cn.idev.excel.converters.Converter;
import cn.idev.excel.metadata.GlobalConfiguration;
import cn.idev.excel.metadata.data.HyperlinkData;
import cn.idev.excel.metadata.data.WriteCellData;
import cn.idev.excel.metadata.property.ExcelContentProperty;


public class StringUrlConvertor implements Converter<String> {
    @Override
    public Class<?> supportJavaTypeKey() {
        return String.class;
    }

    @Override
    public WriteCellData<?> convertToExcelData(String value, ExcelContentProperty contentProperty,
                                               GlobalConfiguration globalConfiguration) {
        WriteCellData<String> objectWriteCellData = new WriteCellData<>(value);
        HyperlinkData hyperlinkData = new HyperlinkData();
        hyperlinkData.setAddress("https://ditu.amap.com/place/"+value);
        hyperlinkData.setHyperlinkType(HyperlinkData.HyperlinkType.URL);
        objectWriteCellData.setHyperlinkData(hyperlinkData);

        return objectWriteCellData;
    }
}
