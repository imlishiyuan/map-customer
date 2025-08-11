package cn.lishiyuan.mapcustomer.domain.amap;

import cn.lishiyuan.mapcustomer.entity.PoiInfo;
import cn.lishiyuan.mapcustomer.utils.IdGenerator;
import com.alibaba.fastjson2.annotation.JSONField;
import jakarta.persistence.Column;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 高德地图POI搜索响应结果（完整字段，extensions=all时返回）
 * 文档参考：https://lbs.amap.com/api/webservice/guide/api/search
 */
@Data
public class SearchResponse {

    private transient boolean shouldRetry = false;

    private transient int nextTryDelay = 0;


    @JSONField(name = "status")
    private int status;       // 状态（1成功，0失败）

    @JSONField(name = "info")
    private String info;         // 状态描述

    @JSONField(name = "count")
    private Integer count;       // 总结果数

    @JSONField(name = "pois")
    private List<Poi> pois;     // POI列表

    /**
     * POI详细信息（extensions=all时的完整字段）
     */
    @Data
    public static class Poi {
        // ---- 基础字段（base模式返回） ----
        @JSONField(name = "id")
        private String id;          // POI唯一标识

        @JSONField(name = "name")
        private String name;        // 名称

        @JSONField(name = "type")
        private String type;        // POI类型（如“充电站”）

        @JSONField(name = "typecode") // poicode
        private String typecode;        // POI类型（如“充电站”）

        @JSONField(name = "location")
        private String location;     // 经纬度（格式："经度,纬度"）

        @JSONField(name = "address")
        private String address;      // 详细地址

        @JSONField(name = "pname")
        private String provinceName;

        @JSONField(name = "cityname")
        private String cityName;    // 城市名称

        @JSONField(name = "adname")
        private String districtName;     // 区县名称

        // ---- 扩展字段（all模式返回） ----
        @JSONField(name = "tel")
        private String phone;        // 联系电话（可能包含多个号码，用|分割）

        @JSONField(name = "website")
        private String website;     // 官网

        @JSONField(name = "business_area")
        private String businessArea; // 商圈名称

        @JSONField(name = "rating")
        private Double rating;      // 评分（0-5分）

        @JSONField(name = "photos")
        private List<Photo> photos; // POI照片列表

        @JSONField(name = "biz_ext")
        private BizExt bizExt;      // 业务扩展信息（如充电桩、停车场等）

        @JSONField(name = "indoor_data")
        private IndoorData indoorData;

        @JSONField(name = "shopinfo")
        private String shopHours;   // 营业时间（格式："09:00-22:00"）

        // ---- 嵌套对象定义 ----
        /**
         * 照片信息（extensions=all时返回）
         */
        @Data
        public static class Photo {
            @JSONField(name = "title")
            private String title;   // 照片标题

            @JSONField(name = "url")
            private String url;     // 照片URL
        }

        /**
         * 业务扩展信息（如充电桩、停车场等）
         */
        @Data
        public static class BizExt {
            @JSONField(name = "cost")
            private String cost;    // 人均消费

            @JSONField(name = "rating")
            private String rating;  // 用户评价分（可能为"4.5"）

        }

        /**
         * 解析经纬度为Double类型（示例工具方法）
         */
        public Double[] parseLocation() {
            if (location == null) return null;
            String[] parts = location.split(",");
            return new Double[]{
                    Double.parseDouble(parts[0]),
                    Double.parseDouble(parts[1])
            };
        }

        /**
         * 室内详细
         */
        public static class IndoorData{
            private String floor; // 楼层
        }
    }

    /**
     * 检查请求状态，失败时抛出异常
     */
    public boolean isSuccess() {
        return status == 1;
    }


    public List<PoiInfo> convertPoiInfo(Long taskId){
        if(isSuccess()) {
            List<PoiInfo> poiInfos = new ArrayList<>();
            for (Poi poi : pois) {
                PoiInfo poiInfo = new PoiInfo();
                poiInfo.setAmapPoiId(poi.id);

                poiInfo.setTriggerId(taskId);

                poiInfo.setFullName(poi.provinceName + poi.cityName + poi.districtName + poi.address + poi.name);

                poiInfo.setName(poi.name);        // 名称

                poiInfo.setType(poi.type);        // POI类型（如“充电站”）

                poiInfo.setAmapTypeCode(poi.typecode);        // POI代码

                if (Objects.nonNull(poi.indoorData) && StringUtils.isNotBlank(poi.indoorData.floor)) {
                    poiInfo.setFloor(poi.indoorData.floor);
                }

                poiInfo.setLocation(poi.location);     // 经纬度（格式："经度,纬度"）

                poiInfo.setAddress(poi.address);      // 详细地址

                poiInfo.setProvinceName(poi.provinceName);

                poiInfo.setCityName(poi.cityName);    // 城市名称

                poiInfo.setDistrictName(poi.districtName);     // 区县名称

                poiInfo.setPhone(poi.phone);        // 联系电话（可能包含多个号码，用|分割）

                poiInfo.setWebsite(poi.website);     // 官网

                if (Objects.nonNull(poi.bizExt) && StringUtils.isNotBlank(poi.bizExt.rating)) {
                    poiInfo.setRating(poi.bizExt.rating);      // 评分（0-5分）
                }

                if (Objects.nonNull(poi.bizExt) && StringUtils.isNotBlank(poi.bizExt.cost)) {
                    poiInfo.setCost(poi.bizExt.cost);      // 评分（0-5分）
                }

                // 图片本地链接
                if (!CollectionUtils.isEmpty(poi.photos)) {
                    String images = poi.photos.stream().map(p -> p.url).collect(Collectors.joining(","));
                    poiInfo.setImages(images);
                }

                // 生成id
                poiInfo.setId(IdGenerator.snowFlakeId());

                poiInfo.setDel(false);

                poiInfo.setCreateTime(LocalDateTime.now());

                poiInfos.add(poiInfo);
            }
            return poiInfos;
        }else {
            return Collections.emptyList();
        }
    }
}