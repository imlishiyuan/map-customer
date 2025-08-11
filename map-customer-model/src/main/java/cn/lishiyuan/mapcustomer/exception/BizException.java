package cn.lishiyuan.mapcustomer.exception;

import lombok.Getter;

import java.io.Serial;

@Getter
public class BizException  extends RuntimeException{
    @Serial
    private static final long serialVersionUID = 1L;

    private int code = 500;

    private String msg;

    private Object data;

    public BizException(String msg) {
        super(msg);
        this.msg = msg;
    }

    public BizException(int code, String msg) {
        super(msg);
        this.code = code;
        this.msg = msg;
    }

    public BizException(String msg, Throwable e) {
        super(msg, e);
        this.msg = msg;
    }

    public BizException(int code, String msg, Throwable e) {
        super(msg, e);
        this.code = code;
        this.msg = msg;
    }

    public BizException(Throwable e) {
        super(e);
    }
}

