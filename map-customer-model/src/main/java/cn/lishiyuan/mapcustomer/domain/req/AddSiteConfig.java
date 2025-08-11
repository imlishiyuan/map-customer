package cn.lishiyuan.mapcustomer.domain.req;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class AddSiteConfig {

    // 爬取接口执行频率,多少毫秒执行一次
    @Max(60_000)
    @Min(300)
    private Integer taskRate = 300;

    // 每个key最多可以有多少个任务在执行
    @Max(30)
    @Min(1)
    private Integer akTask = 3;

    // 零时key可以有几个任务执行
    @Max(3)
    @Min(1)
    private Integer tempAkTask = 1;

    // 零时key最多可提交几个任务
    @Max(30)
    @Min(1)
    private Integer tempAkMaxTask = 1;

    // 每天可以生成多少个临时key
    @Max(30)
    @Min(1)
    private Integer tempAk = 1;

    // 每个零时key有几天过期
    @Max(7)
    @Min(1)
    private Integer tempAkExpired = 1;

}
