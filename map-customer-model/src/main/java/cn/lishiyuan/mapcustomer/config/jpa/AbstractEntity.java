package cn.lishiyuan.mapcustomer.config.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@MappedSuperclass
public abstract class AbstractEntity {
    @Column(name = "create_time")
    private LocalDateTime createTime;

    @Column(name = "del")
    private boolean del;

    protected AbstractEntity() {
        this.createTime = LocalDateTime.now();
        this.del = false;
    }
}
