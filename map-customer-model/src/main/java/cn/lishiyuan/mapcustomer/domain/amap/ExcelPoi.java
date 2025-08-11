package cn.lishiyuan.mapcustomer.domain.amap;

import cn.idev.excel.annotation.ExcelProperty;
import cn.lishiyuan.mapcustomer.entity.PoiInfo;
import cn.lishiyuan.mapcustomer.utils.StringUrlConvertor;
import cn.lishiyuan.mapcustomer.utils.StringUrlImageConvertor;
import cn.lishiyuan.mapcustomer.utils.StringUrlLinkConvertor;
import lombok.Data;
import org.springframework.beans.BeanUtils;

@Data
public class ExcelPoi {

    @ExcelProperty(value = "地图位置",converter = StringUrlConvertor.class)
    private String amapPoiId;

    @ExcelProperty("全称")
    private String fullName;

    @ExcelProperty("名称")
    private String name;        // 名称

    @ExcelProperty("联系电话（多个使用;分割）")
    private String phone;        // 联系电话（可能包含多个号码，用|分割）

    @ExcelProperty("业务类型")
    private String type;        // POI类型（如“充电站”）

    @ExcelProperty("所在楼层")
    private String floor;        // 楼层

    @ExcelProperty("省")
    private String provinceName;

    @ExcelProperty("市")
    private String cityName;    // 城市名称

    @ExcelProperty("区/县")
    private String districtName;     // 区县名称

    @ExcelProperty("详细地址")
    private String address;      // 详细地址

    @ExcelProperty(value = "官网")
    private String website;     // 官网

    @ExcelProperty("评分（0-5）")
    private String rating;      // 评分（0-5分）

    @ExcelProperty("人均消费")
    private String cost; // 人均消费

//    @ExcelProperty(value = "展示图片",converter = StringUrlImageConvertor.class)
//    private String images;

    @ExcelProperty(value = "图片链接",converter = StringUrlLinkConvertor.class)
    private String imageLink;

    public static ExcelPoi fromPoiInfo(PoiInfo poiInfo) {
        ExcelPoi excelPoi = new ExcelPoi();
        BeanUtils.copyProperties(poiInfo,excelPoi);
        excelPoi.setImageLink(poiInfo.getImages());
        return excelPoi;
    }
}
