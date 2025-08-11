package cn.lishiyuan.mapcustomer.task;

import cn.lishiyuan.mapcustomer.service.AccessKeyService;
import cn.lishiyuan.mapcustomer.service.TaskService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

@Component
@Slf4j
public class AkTask {

    private final static ReentrantLock TASK_LOCK = new ReentrantLock();

    @Resource
    private AccessKeyService accessKeyService;

    // 每天0点执行
    @Scheduled(cron = "0 0 0 * * *")
    public void runTask() {
        try{
            if (TASK_LOCK.tryLock(5, TimeUnit.SECONDS)) {
                StopWatch stopWatch = new StopWatch();
                stopWatch.start();
                log.info("开始执行重置任务");
                try{
                    accessKeyService.reset();
                }catch (Exception e){
                    log.warn("执行重置任务异常",e);
                }
                stopWatch.stop();
                log.info("完成执行重置任务: {} ms",stopWatch.getTotalTimeMillis());
                TASK_LOCK.unlock();
            }else {
                log.info("执行重置任务,获取锁失败");
            }
        }catch (InterruptedException exception){
            log.error("执行重置任务，获取锁错误",exception);
        }
    }

}
