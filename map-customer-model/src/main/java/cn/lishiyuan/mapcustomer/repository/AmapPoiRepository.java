package cn.lishiyuan.mapcustomer.repository;

import cn.lishiyuan.mapcustomer.config.jpa.BaseJpaRepository;
import cn.lishiyuan.mapcustomer.entity.AccessKey;
import cn.lishiyuan.mapcustomer.entity.AmapPoi;
import org.springframework.stereotype.Repository;

@Repository
public interface AmapPoiRepository extends BaseJpaRepository<AmapPoi, Long> {

}
