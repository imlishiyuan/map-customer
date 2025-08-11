package cn.lishiyuan.mapcustomer.config.biz;

import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;

public abstract class AbstractService {
    @Resource
    protected JPAQueryFactory jpaQueryFactory;

    @Autowired
    protected ApplicationEventPublisher applicationEventPublisher;

}
