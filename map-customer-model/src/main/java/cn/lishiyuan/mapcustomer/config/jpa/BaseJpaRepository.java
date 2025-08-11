package cn.lishiyuan.mapcustomer.config.jpa;

import org.springframework.data.jpa.repository.support.JpaRepositoryImplementation;
import org.springframework.data.querydsl.ListQuerydslPredicateExecutor;
import org.springframework.data.repository.NoRepositoryBean;



@NoRepositoryBean
public interface BaseJpaRepository<T,ID> extends JpaRepositoryImplementation<T, ID>,  ListQuerydslPredicateExecutor<T> {

}
