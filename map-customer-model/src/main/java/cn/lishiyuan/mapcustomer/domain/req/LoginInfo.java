package cn.lishiyuan.mapcustomer.domain.req;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginInfo {
    @NotBlank(message = "授权码不能为空")
    private String ak;
}
