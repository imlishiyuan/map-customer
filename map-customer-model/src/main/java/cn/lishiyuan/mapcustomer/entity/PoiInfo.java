package cn.lishiyuan.mapcustomer.entity;

import cn.lishiyuan.mapcustomer.config.jpa.AbstractEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * 服务地址表
 */
@Getter
@Setter
@Entity
@Table(name = "poi_info", schema = "map-customer")
public class PoiInfo extends AbstractEntity {
    @Id
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "amap_poi_id")
    private String amapPoiId;

    // 爬取的商户信息需要先入库
    // 省市区
    // 省市区地址+ 商户名称
    @Column(name = "full_name")
    private String fullName;

    @Column(name = "name")
    private String name;        // 名称

    @Column(name = "type")
    private String type;        // POI类型（如“充电站”）

    @Column(name = "amap_type_code")
    private String amapTypeCode;        // POI代码

    @Column(name = "floor")
    private String floor;        // 楼层

    @Column(name = "location")
    private String location;     // 经纬度（格式："经度,纬度"）

    @Column(name = "address")
    private String address;      // 详细地址

    @Column(name = "city_name")
    private String cityName;    // 城市名称

    @Column(name = "district_name")
    private String districtName;     // 区县名称

    @Column(name = "phone")
    private String phone;        // 联系电话（可能包含多个号码，用|分割）

    @Column(name = "website")
    private String website;     // 官网

    @Column(name = "rating")
    private String rating;      // 评分（0-5分）

    @Column(name = "cost")
    private String cost; // 人均消费

    // 图片本地链接
    @Column(name = "images")
    private String images;

    @Column(name = "province_name")
    private String provinceName;

    @Column(name = "trigger_id")
    private Long triggerId;


}
