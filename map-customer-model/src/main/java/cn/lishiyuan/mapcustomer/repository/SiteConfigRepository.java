package cn.lishiyuan.mapcustomer.repository;

import cn.lishiyuan.mapcustomer.config.jpa.BaseJpaRepository;
import cn.lishiyuan.mapcustomer.entity.SiteConfig;
import org.springframework.stereotype.Repository;

@Repository
public interface SiteConfigRepository extends BaseJpaRepository<SiteConfig, Long> {
    //查询最新一条记录

    SiteConfig findFirstByDelIsFalseOrderByCreateTimeDesc();
}
