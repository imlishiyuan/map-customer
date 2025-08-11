package cn.lishiyuan.mapcustomer.repository;

import cn.lishiyuan.mapcustomer.config.jpa.BaseJpaRepository;
import cn.lishiyuan.mapcustomer.entity.AmapPoi;
import cn.lishiyuan.mapcustomer.entity.PoiInfo;
import org.springframework.stereotype.Repository;

@Repository
public interface PoiInfoRepository extends BaseJpaRepository<PoiInfo, Long> {

}
