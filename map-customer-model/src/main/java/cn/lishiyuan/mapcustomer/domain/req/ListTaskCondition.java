package cn.lishiyuan.mapcustomer.domain.req;

import cn.lishiyuan.mapcustomer.domain.AbstractPage;
import lombok.Data;

@Data
public class ListTaskCondition extends AbstractPage {

    private String city;

    private String types;

    private String keywords;

    private String status;

}
