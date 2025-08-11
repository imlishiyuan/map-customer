package cn.lishiyuan.mapcustomer.config;

import cn.lishiyuan.mapcustomer.entity.SiteConfig;
import cn.lishiyuan.mapcustomer.repository.SiteConfigRepository;
import cn.lishiyuan.mapcustomer.utils.IdGenerator;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Objects;

@Component
@Slf4j
public class SiteRunner implements ApplicationRunner {
    @Resource
    private SiteConfigRepository siteConfigRepository;
    @Override
    public void run(ApplicationArguments args) {
        //
        SiteConfig top = siteConfigRepository.findFirstByDelIsFalseOrderByCreateTimeDesc();
        if (Objects.nonNull(top)) {
            return;
        }
        top = new SiteConfig();
        top.setDel(false);
        top.setCreateTime(LocalDateTime.now());
        top.setId(IdGenerator.snowFlakeId());
        top.setAkTask(3);
        top.setTaskRate(300);
        top.setTempAk(1);
        top.setTempAkExpired(1);
        top.setTempAkMaxTask(1);
        top.setTempAkTask(1);

        siteConfigRepository.save(top);
        log.info("初始化网站配置完成");
    }
}
