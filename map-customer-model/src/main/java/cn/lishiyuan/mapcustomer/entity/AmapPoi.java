package cn.lishiyuan.mapcustomer.entity;

import cn.lishiyuan.mapcustomer.config.jpa.AbstractEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * 高德地图的POI对照表
 */
@Getter
@Setter
@Entity
@Table(name = "amap_poi", schema = "map-customer")
public class AmapPoi extends AbstractEntity {
    @Id
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "code", nullable = false)
    private String code;

    @Column(name = "cat", nullable = false)
    private String cat;

    @Column(name = "cat_en", nullable = false)
    private String catEn;

    @Column(name = "level", nullable = false)
    private int level;

    // 大类
    @Column(name = "big_cat_id")
    private Long bigCatId;

    @Column(name = "big_cat_code")
    private String bigCatCode;

    @Column(name = "big_cat")
    private String bigCat;

    @Column(name = "big_cat_en")
    private String bigCatEn;

    // 中类
    @Column(name = "mid_cat_id")
    private Long midCatId;

    @Column(name = "mid_cat")
    private String midCat;

    @Column(name = "mid_cat_code")
    private String midCatCode;

    @Column(name = "mid_cat_en")
    private String midCatEn;

    // 小类
    @Column(name = "sub_cat_id")
    private Long subCatId;

    @Column(name = "sub_cat")
    private String subCat;

    @Column(name = "sub_cat_code")
    private String subCatCode;

    @Column(name = "sub_cat_en")
    private String subCatEn;

    // 父级
    @Column(name = "parent_cat_id")
    private Long parentCatId;

    @Column(name = "parent_cat")
    private String parentCat;

    @Column(name = "parent_cat_code")
    private String parentCatCode;

    @Column(name = "parent_cat_en")
    private String parentCatEn;

}
