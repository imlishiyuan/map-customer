package cn.lishiyuan.mapcustomer.service;

import cn.lishiyuan.mapcustomer.config.admin.AdminProperties;
import cn.lishiyuan.mapcustomer.config.amap.AMapProperties;
import cn.lishiyuan.mapcustomer.config.biz.AbstractService;
import cn.lishiyuan.mapcustomer.config.context.AccountContext;
import cn.lishiyuan.mapcustomer.domain.amap.SearchRequest;
import cn.lishiyuan.mapcustomer.domain.amap.SearchResponse;
import cn.lishiyuan.mapcustomer.domain.req.AddTask;
import cn.lishiyuan.mapcustomer.domain.req.ListTaskCondition;
import cn.lishiyuan.mapcustomer.entity.QTaskInfo;
import cn.lishiyuan.mapcustomer.entity.TaskInfo;
import cn.lishiyuan.mapcustomer.enums.AmapErrorCodeEnum;
import cn.lishiyuan.mapcustomer.enums.TaskStatusEnum;
import cn.lishiyuan.mapcustomer.exception.BizException;
import cn.lishiyuan.mapcustomer.repository.TaskInfoRepository;
import cn.lishiyuan.mapcustomer.utils.HttpUtil;
import cn.lishiyuan.mapcustomer.utils.IdGenerator;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Exchanger;
import java.util.concurrent.Phaser;

@Slf4j
@Service
public class AmapAccessor extends AbstractService {

    @Resource
    private AMapProperties aMapProperties;

    private static final String API_URL = "https://restapi.amap.com/v3/place/text";

    public SearchResponse poi(SearchRequest request){

        request.setKey(aMapProperties.getAccessKey());
        String params = request.buildParams();

        SearchResponse searchResponse = HttpUtil.getJSON(API_URL + "?" + params, SearchResponse.class);

        if(searchResponse.isSuccess()){
            return searchResponse;
        }else {
            if ("ENGINE_RESPONSE_DATA_ERROR".equals(searchResponse.getInfo())) {
                // 高德服务内部错误，服务响应失败。
                throw new BizException("高德地图接口错误");
            }else {
                AmapErrorCodeEnum amapErrorCodeEnum = AmapErrorCodeEnum.fromInfo(searchResponse.getInfo());
                if(Objects.nonNull(amapErrorCodeEnum)){
                    // 可解析的错误
                    if(amapErrorCodeEnum == AmapErrorCodeEnum.ACCESS_TOO_FREQUENT){
                        // 一分钟以后处理
                        searchResponse.setNextTryDelay(1000 * 60);
                        searchResponse.setShouldRetry(true);
                    }
                    throw new BizException("高德错误："+amapErrorCodeEnum.getDescription());
                }else {
                    throw new BizException("高德错误：未知错误");
                }
            }
        }
    }

}
