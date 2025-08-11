package cn.lishiyuan.mapcustomer.domain;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class HttpResponse {

    public static final int SUCCESS = 200;

    public static final int NO_AUTH = 403;

    public static final int ERROR = 500;

    private int code = ERROR;

    private String msg;

    private Object data;
}
