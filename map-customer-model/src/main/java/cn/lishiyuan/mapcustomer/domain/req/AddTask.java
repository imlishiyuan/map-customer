package cn.lishiyuan.mapcustomer.domain.req;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AddTask {

    @NotBlank(message = "关键字不能为空")
    private String keywords;     // 关键字（如“充电站|酒店”）

    @NotBlank(message = "类目不能为空")
    private String types;

    @NotBlank(message = "类目不能为空")
    private String typesName;

    @NotBlank(message = "城市不能为空")
    private String city;

    @NotBlank(message = "城市不能为空")
    private String cityName;

    @NotBlank(message = "省不能为空")
    private String province;

    @NotBlank(message = "省不能为空")
    private String provinceName;

    private String district;

    private String districtName;

}
