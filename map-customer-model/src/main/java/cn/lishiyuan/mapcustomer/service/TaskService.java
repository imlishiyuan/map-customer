package cn.lishiyuan.mapcustomer.service;

import cn.idev.excel.FastExcel;
import cn.lishiyuan.mapcustomer.config.admin.AdminProperties;
import cn.lishiyuan.mapcustomer.config.biz.AbstractService;
import cn.lishiyuan.mapcustomer.config.context.AccountContext;
import cn.lishiyuan.mapcustomer.domain.amap.ExcelPoi;
import cn.lishiyuan.mapcustomer.domain.amap.SearchRequest;
import cn.lishiyuan.mapcustomer.domain.amap.SearchResponse;
import cn.lishiyuan.mapcustomer.domain.req.AddTask;
import cn.lishiyuan.mapcustomer.domain.req.ListTaskCondition;
import cn.lishiyuan.mapcustomer.domain.req.TaskDetailCondition;
import cn.lishiyuan.mapcustomer.entity.*;
import cn.lishiyuan.mapcustomer.enums.TaskStatusEnum;
import cn.lishiyuan.mapcustomer.exception.BizException;
import cn.lishiyuan.mapcustomer.repository.PoiInfoRepository;
import cn.lishiyuan.mapcustomer.repository.SiteConfigRepository;
import cn.lishiyuan.mapcustomer.repository.TaskInfoRepository;
import cn.lishiyuan.mapcustomer.utils.IdGenerator;
import cn.lishiyuan.mapcustomer.utils.QiniuUitls;
import com.querydsl.core.types.dsl.BooleanExpression;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.io.File;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TaskService extends AbstractService {

    @Resource
    private TaskInfoRepository taskInfoRepository;

    @Resource
    private SiteConfigRepository siteConfigRepository;

    @Resource
    private AdminProperties adminProperties;
    @Autowired
    private PoiInfoRepository poiInfoRepository;

    @Autowired
    private PlatformTransactionManager platformTransactionManager;
    @Autowired
    private TransactionDefinition transactionDefinition;


    @PostConstruct
    public void init(){

    }


    @Resource
    private AmapAccessor amapAccessor;

    // 提交一个任务
    public TaskInfo submitTaskInfo(AddTask addTask){
        AccountContext me = AccountContext.me();

        if (Objects.isNull(me)){
            throw new BizException("未登录，或者被挤下线");
        }

        if(Objects.isNull(me.getAccount())){
            throw new BizException("未登录，或者被挤下线");
        }

        SiteConfig siteConfig = siteConfigRepository.findFirstByDelIsFalseOrderByCreateTimeDesc();

        if(me.getAccount().isTemp() && Objects.nonNull(siteConfig)){
            // 临时授权需要限制
            QTaskInfo qTaskInfo = QTaskInfo.taskInfo;
            BooleanExpression expression = qTaskInfo.del.isFalse().and(qTaskInfo.belongId.eq(me.getAccount().getId()));
            long count = taskInfoRepository.count(expression);
            if(count >= siteConfig.getTempAkMaxTask()){
                throw new BizException("你提交的任务已经达到上限");
            }
            expression = expression.and(qTaskInfo.status.eq(TaskStatusEnum.RUNNING.code));
            count = taskInfoRepository.count(expression);

            if(count >= siteConfig.getTempAkTask()){
                throw new BizException("你已有任务在执行");
            }
        }

        if(Objects.nonNull(siteConfig)){
            QTaskInfo qTaskInfo = QTaskInfo.taskInfo;
            BooleanExpression expression = qTaskInfo.del.isFalse().and(qTaskInfo.belongId.eq(me.getAccount().getId())).and(qTaskInfo.status.eq(TaskStatusEnum.RUNNING.code));
            long count = taskInfoRepository.count(expression);
            if(count >= siteConfig.getAkTask()){
                throw new BizException("你正在执行的任务已达上限");
            }
        }

        LocalDateTime now = LocalDateTime.now();
        // task
        TaskInfo taskInfo = new TaskInfo();

        BeanUtils.copyProperties(addTask, taskInfo);

        taskInfo.setId(IdGenerator.snowFlakeId());
        taskInfo.setDel(false);
        taskInfo.setCreateTime(now);
        taskInfo.setBelongId(me.getAccount().getId());
        taskInfo.setStatus(TaskStatusEnum.RUNNING.code);

        return taskInfoRepository.save(taskInfo);
    }

    // 提交一个任务
    public Page<TaskInfo> listTask(ListTaskCondition condition){
        AccountContext me = AccountContext.me();

        if (Objects.isNull(me)){
            throw new BizException("未登录，或者被挤下线");
        }

        AccountContext.Account account = me.getAccount();
        if(Objects.isNull(account)){
            throw new BizException("未登录，或者被挤下线");
        }

        QTaskInfo qTaskInfo = QTaskInfo.taskInfo;
        BooleanExpression expression = qTaskInfo.del.isFalse();

        expression= expression.and(qTaskInfo.belongId.eq(me.getAccount().getId()));

        if(StringUtils.isNotBlank(condition.getStatus())){
            expression =expression.and(qTaskInfo.status.eq(condition.getStatus()));
        }

        if(StringUtils.isNotBlank(condition.getCity())){
            expression = expression.and(qTaskInfo.city.contains(condition.getCity()));
        }

        if (StringUtils.isNotBlank(condition.getTypes())){
            expression = expression.and(qTaskInfo.types.contains(condition.getTypes()));
        }

        if (StringUtils.isNotBlank(condition.getKeywords())){
            expression = expression.and(qTaskInfo.keywords.contains(condition.getKeywords()));
        }

        PageRequest pageRequest = PageRequest.of(condition.getPageNum() - 1, condition.getPageSize());

        Page<TaskInfo> taskInfos = taskInfoRepository.findAll(expression, pageRequest);
        log.info("查询任务,condition= {} , account={}",condition,me.getAccount());
        return taskInfos;
    }


    // 重试
    @Transactional(rollbackFor = Exception.class)
    public TaskInfo retry(Long id){
        AccountContext me = AccountContext.me();
        if (Objects.isNull(me)) {
            throw new BizException("权限不足");
        }

        if (Objects.isNull(me.getAccount())) {
            throw new BizException("权限不足");
        }

        TaskInfo taskInfo = taskInfoRepository.findByIdAndBelongIdAndDelIsFalse(id, me.getAccount().getId());
        if(Objects.isNull(taskInfo)){
            throw new BizException("不存在任务");
        }

        if(!Objects.equals(TaskStatusEnum.FAILED.code,taskInfo.getStatus())){
            throw new BizException("任务状态不支持重试");
        }

        QTaskInfo qTaskInfo = QTaskInfo.taskInfo;
        jpaQueryFactory.update(qTaskInfo)
                .set(qTaskInfo.status, TaskStatusEnum.RUNNING.code)
                .set(qTaskInfo.password,"")
                .set(qTaskInfo.error,"")
                .where(qTaskInfo.id.eq(id))
                .execute();

        return taskInfo;
    }

    // 执行任务

    public void runTask(){
        while(true){
            Pageable pageable = Pageable.ofSize(10);
            QTaskInfo qTaskInfo = QTaskInfo.taskInfo;
            BooleanExpression booleanExpression = qTaskInfo.del.isFalse().and(qTaskInfo.status.eq(TaskStatusEnum.RUNNING.code));
            Page<TaskInfo> taskInfos = taskInfoRepository.findAll(booleanExpression,pageable);
            if(taskInfos.getContent().isEmpty()){
                log.info("全部任务执行完成");
                return;
            }

            for (TaskInfo taskInfo : taskInfos.getContent()) {

                List<PoiInfo> poiInfos = new ArrayList<>();

                boolean haveNext = true;
                int page = 1;
                int size = 25;
                // 最多重试3次
                int retry = 3;

                boolean doContinue = false;

                for(;haveNext;){
                    // 条件查询数据
                    SearchRequest searchRequest = new SearchRequest();
                    if(StringUtils.isNotBlank(taskInfo.getDistrict())){
                        searchRequest.setCity(taskInfo.getDistrict());
                    }else {
                        searchRequest.setCity(taskInfo.getCity());
                    }
                    searchRequest.setTypes(taskInfo.getTypes());
                    searchRequest.setKeywords(taskInfo.getKeywords());
                    searchRequest.setExtensions("all");
                    searchRequest.setPage(page);
                    searchRequest.setOffset(size);
                    // 查询数据
                    SearchResponse searchResponse = null;
                    try{
                        searchResponse = amapAccessor.poi(searchRequest);

                        // 数据文件
                        if(searchResponse.isSuccess()){
                            if((page * size) >= searchResponse.getCount()){
                                // 如果已经到达最后一页，则不再翻页
                                haveNext = false;
                            }
                            List<PoiInfo> poiInfoList = searchResponse.convertPoiInfo(taskInfo.getId());
                            poiInfos.addAll(poiInfoList);
                            page ++ ;
                        }

                    }catch (BizException e){
                        if(Objects.nonNull(searchResponse)){
                            if(searchResponse.isShouldRetry()){
                                if(retry > 0){
                                    retry --;
                                    try {
                                        Thread.sleep(searchResponse.getNextTryDelay());
                                    } catch (InterruptedException interruptedException) {
                                        log.info("延迟失败。msg={}",interruptedException.getMessage());
                                    }
                                }else {
                                    log.info("任务重试超过最大限制，taskid={}",taskInfo.getId());
                                    taskInfo.setError(e.getMsg());
                                    taskInfo.setStatus(TaskStatusEnum.FAILED.code);
                                    taskInfoRepository.save(taskInfo);
                                    doContinue = true;
                                }

                            }else {
                                log.info("接口错误，taskid={}",taskInfo.getId());
                                taskInfo.setError(e.getMsg());
                                taskInfo.setStatus(TaskStatusEnum.FAILED.code);
                                taskInfoRepository.save(taskInfo);
                                doContinue = true;
                            }
                        }
                    }
                }

                if(doContinue){
                    continue;
                }

                poiInfos = poiInfos.stream().collect(Collectors.toMap(PoiInfo::getAmapPoiId, Function.identity(),(v1,v2) -> v2)).values().stream().toList();

                List<String> amapId = poiInfos.stream().map(PoiInfo::getAmapPoiId).toList();

                if(!CollectionUtils.isEmpty(amapId)){
                    TransactionStatus transaction = platformTransactionManager.getTransaction(transactionDefinition);
                    try{
                        QPoiInfo qPoiInfo = QPoiInfo.poiInfo;
                        BooleanExpression expression = qPoiInfo.del.isFalse().and(qPoiInfo.amapPoiId.in(amapId));
                        // 删除旧数据
                        jpaQueryFactory.delete(qPoiInfo).where(expression).execute();
                        platformTransactionManager.commit(transaction);
                    }catch (Throwable e){
                        log.info("删除旧数据出错");
                        platformTransactionManager.rollback(transaction);
                    }
                }

                if(CollectionUtils.isEmpty(poiInfos)){
                    log.info("无数据，taskid={}",taskInfo.getId());
                    taskInfo.setError("无数据");
                    taskInfo.setStatus(TaskStatusEnum.FAILED.code);
                    taskInfoRepository.save(taskInfo);
                    continue;
                }

                // 保存零时数据
                poiInfoRepository.saveAllAndFlush(poiInfos);


                // 有号码和图片的项目
                List<PoiInfo> poiInfosHavePhone = poiInfos.stream().filter(p -> {
                    boolean havePhone = StringUtils.isNotBlank(p.getPhone()) && !Objects.equals("[]", p.getPhone());
                    boolean havePic = StringUtils.isNotBlank(p.getImages()) && !Objects.equals("[]", p.getImages());
                    return havePhone && havePic;
                }).toList();


                // 文件上传
                try {

                    // 下载图片到本地
                    List<ExcelPoi> excelPois = poiInfosHavePhone.stream().map(ExcelPoi::fromPoiInfo).toList();

                    // 创建表格文件
                    // 生成4位密码
//                    String password = RandomStringUtils.randomNumeric(4);

                    String prefix = taskInfo.getId().toString();
                    String suffix = ".xlsx";

                    File xlsxFile = File.createTempFile(prefix,suffix);
                    // 。
                    FastExcel.write(xlsxFile).sheet(0).head(ExcelPoi.class).doWrite(excelPois);
                    // 上传到七牛

                    String upload = QiniuUitls.upload(xlsxFile, "poi-excel/" + prefix + suffix);

//                    taskInfo.setPassword(password);
                    taskInfo.setFile(upload);
                    taskInfo.setStatus(TaskStatusEnum.FINISHED.code);
                    taskInfoRepository.save(taskInfo);
                    log.info("任务完成taskid={}",taskInfo.getId());
                }catch (Exception e){
                    log.info("任务失败taskid={}",taskInfo.getId(),e);
                    taskInfo.setError(e.getMessage());
                    taskInfo.setStatus(TaskStatusEnum.FAILED.code);
                    taskInfoRepository.save(taskInfo);
                }

            }


        }
    }


    public TaskInfo detail(Long id) {
        AccountContext me = AccountContext.me();
        if (Objects.isNull(me)) {
            throw new BizException("权限不足");
        }

        if (Objects.isNull(me.getAccount())) {
            throw new BizException("权限不足");
        }

        TaskInfo taskInfo = taskInfoRepository.findByIdAndBelongIdAndDelIsFalse(id, me.getAccount().getId());
        if(Objects.isNull(taskInfo)){
            throw new BizException("不存在任务");
        }

        return taskInfo;
    }

}
