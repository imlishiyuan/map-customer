package cn.lishiyuan.mapcustomer.controller;


import cn.lishiyuan.mapcustomer.domain.SimplePage;
import cn.lishiyuan.mapcustomer.domain.req.AddTask;
import cn.lishiyuan.mapcustomer.domain.req.ListTaskCondition;
import cn.lishiyuan.mapcustomer.domain.req.TaskDetailCondition;
import cn.lishiyuan.mapcustomer.entity.PoiInfo;
import cn.lishiyuan.mapcustomer.entity.TaskInfo;
import cn.lishiyuan.mapcustomer.service.TaskService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("task")
public class TaskController {

    @Resource
    private TaskService taskService;

    @PostMapping("submit")
    public TaskInfo submitTask(@RequestBody @Valid AddTask addTask){
        // 校验
        return taskService.submitTaskInfo(addTask);
    }

    @GetMapping("detail")
    public TaskInfo detail(@RequestParam("id") Long id){
        // 校验
        return taskService.detail(id);
    }

    @PostMapping("item")
    public Page<PoiInfo> item(@RequestBody TaskDetailCondition taskDetailCondition){
        // 校验
        return null;
    }

    @PostMapping("list")
    public SimplePage<TaskInfo> listTask(@RequestBody @Valid ListTaskCondition condition){
        // 校验
        Page<TaskInfo> taskInfos = taskService.listTask(condition);
        return SimplePage.of(taskInfos);
    }


    @GetMapping("retry")
    public TaskInfo retry(@RequestParam("id") Long id){
        return taskService.retry(id);
    }

}
