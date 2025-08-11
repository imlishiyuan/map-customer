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
@Table(name = "site_config", schema = "map-customer")
public class SiteConfig extends AbstractEntity {
    @Id
    @Column(name = "id", nullable = false)
    private Long id;

    // 站点设置,上个版本的id
    @Column(name = "before_id")
    private Long beforeId;

    // 爬取接口执行频率,多少毫秒执行一次
    @Column(name="task_rate")
    private Integer taskRate;

    // 每个key最多可以有多少个任务在执行
    @Column(name="ak_task")
    private Integer akTask;

    // 零时key可以有几个任务执行
    @Column(name="temp_ak_task")
    private Integer tempAkTask;

    // 零时key最多可提交几个任务
    @Column(name="temp_ak_max_task")
    private Integer tempAkMaxTask;

    // 每天可以生成多少个临时key
    @Column(name="temp_ak")
    private Integer tempAk;

    // 每个零时key有几天过期
    @Column(name="temp_ak_expired")
    private Integer tempAkExpired;



}
