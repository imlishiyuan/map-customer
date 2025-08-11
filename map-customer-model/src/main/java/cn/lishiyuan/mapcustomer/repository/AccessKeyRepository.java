package cn.lishiyuan.mapcustomer.repository;

import cn.lishiyuan.mapcustomer.config.jpa.BaseJpaRepository;
import cn.lishiyuan.mapcustomer.entity.AccessKey;
import cn.lishiyuan.mapcustomer.entity.SiteConfig;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface AccessKeyRepository extends BaseJpaRepository<AccessKey, Long> {
    AccessKey findByAkAndDelIsFalseAndExpiredGreaterThan(String ak,LocalDateTime now);
}
