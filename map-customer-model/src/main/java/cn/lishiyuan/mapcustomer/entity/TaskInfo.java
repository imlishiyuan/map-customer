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
@Table(name = "task_info", schema = "map-customer")
public class TaskInfo extends AbstractEntity {
    @Id
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "belong_id", nullable = false)
    private Long belongId;

    @Column(name = "keywords")
    private String keywords;     // 关键字（如“充电站|酒店”）

    @Column(name = "types")
    private String types;

    @Column(name = "types_name")
    private String typesName;

    @Column(name = "district")
    private String district;

    @Column(name = "district_name")
    private String districtName;

    @Column(name = "city")
    private String city;

    @Column(name = "city_name")
    private String cityName;

    @Column(name = "province")
    private String province;

    @Column(name = "province_name")
    private String provinceName;

    @Column(name = "status")
    private String status;

    @Column(name = "file")
    private String file;

    @Column(name = "error")
    private String error;

    @Column(name = "password")
    private String password;


}
