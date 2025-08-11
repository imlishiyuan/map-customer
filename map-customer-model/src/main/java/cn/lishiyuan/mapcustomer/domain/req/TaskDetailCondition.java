package cn.lishiyuan.mapcustomer.domain.req;

import cn.lishiyuan.mapcustomer.domain.AbstractPage;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TaskDetailCondition extends AbstractPage {
    @NotBlank
    private Long taskId;

}
