package cn.lishiyuan.mapcustomer.domain;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public abstract class AbstractPage {
    @Min(value = 1,message = "页码不能小于1")
    private Integer pageNum = 1;
    @Max(value = 1000,message = "页长不能大于1000")
    private Integer pageSize = 9;
}
