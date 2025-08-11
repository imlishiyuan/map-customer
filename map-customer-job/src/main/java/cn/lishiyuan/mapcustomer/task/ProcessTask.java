package cn.lishiyuan.mapcustomer.task;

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
public class ProcessTask {

    private final static ReentrantLock TASK_LOCK = new ReentrantLock();

    @Resource
    private TaskService taskService;

    // 每五分钟执行一次
    @Scheduled(fixedDelay = 5,timeUnit = TimeUnit.MINUTES)
    public void runTask() {
        try{
            if (TASK_LOCK.tryLock(5, TimeUnit.SECONDS)) {
                StopWatch stopWatch = new StopWatch();
                stopWatch.start();
                log.info("开始执行用户提交的任务");
                try{
                    taskService.runTask();
                }catch (Exception e){
                    log.warn("执行用户提交的任务异常",e);
                }
                stopWatch.stop();
                log.info("完成执行用户提交的任务: {} ms",stopWatch.getTotalTimeMillis());
                TASK_LOCK.unlock();
            }else {
                log.info("执行用户提交的任务,获取锁失败");
            }
        }catch (InterruptedException exception){
            log.error("执行用户提交的任务，获取锁错误",exception);
        }
    }

}
