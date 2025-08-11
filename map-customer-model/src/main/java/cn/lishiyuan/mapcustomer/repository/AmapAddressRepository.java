package cn.lishiyuan.mapcustomer.repository;

import cn.lishiyuan.mapcustomer.config.jpa.BaseJpaRepository;
import cn.lishiyuan.mapcustomer.entity.AmapAddress;
import cn.lishiyuan.mapcustomer.entity.TaskInfo;
import org.springframework.stereotype.Repository;

@Repository
public interface AmapAddressRepository extends BaseJpaRepository<AmapAddress, Long> {

}
