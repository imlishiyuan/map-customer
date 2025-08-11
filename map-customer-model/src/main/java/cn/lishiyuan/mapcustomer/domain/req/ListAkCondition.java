package cn.lishiyuan.mapcustomer.domain.req;

import cn.lishiyuan.mapcustomer.domain.AbstractPage;
import lombok.Data;

@Data
public class ListAkCondition extends AbstractPage {

    private String name;

    private Long id;

}
