package cn.lishiyuan.mapcustomer.entity;

import cn.lishiyuan.mapcustomer.config.jpa.AbstractEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * 高德地图的地址对照表
 */
@Getter
@Setter
@Entity
@Table(name = "amap_address", schema = "map-customer")
public class AmapAddress extends AbstractEntity {
    @Id
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "adcode", nullable = false)
    private String adcode;

    @Column(name = "citycode", nullable = false)
    private String citycode;

    @Column(name = "level", nullable = false)
    private int level;

    @Column(name = "province_id")
    private Long provinceId;

    @Column(name = "province")
    private String province;

    @Column(name = "province_adcode")
    private String provinceAdcode;

    @Column(name = "city_id")
    private Long cityId;

    @Column(name = "city")
    private String city;

    @Column(name = "city_adcode")
    private String cityAdcode;

    @Column(name = "district")
    private String district;

    @Column(name = "district_id")
    private Long districtId;

    @Column(name = "district_adcode")
    private String districtAdcode;

    @Column(name = "parent")
    private String parent;

    @Column(name = "parent_adcode")
    private String parentAdcode;

    @Column(name = "parent_id")
    private Long parentId;

}
