package cn.lishiyuan.mapcustomer.entity;

import cn.lishiyuan.mapcustomer.config.jpa.AbstractEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;


/**
 * 服务地址表
 */
@Getter
@Setter
@Entity
@Table(name = "access_key", schema = "map-customer")
public class AccessKey extends AbstractEntity {
    @Id
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "name")
    private String name;

    @Size(max = 256)
    @Column(name = "ak", length = 256)
    private String ak;

    // 过期时间
    @Column(name = "expired")
    private LocalDateTime expired;

    @Column(name = "temp")
    private Boolean temp = false;


}
