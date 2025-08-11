package cn.lishiyuan.mapcustomer.config.context;

import com.alibaba.ttl.TransmittableThreadLocal;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AccountContext {
    public static final TransmittableThreadLocal<AccountContext> ME = new TransmittableThreadLocal<>();

    private Account account;

    public AccountContext(Account account) {
        this.account = account;
    }

    public static AccountContext me(){
        return ME.get();
    }

    public static void remove(){
        ME.remove();
    }

    public static void set(Account account){
        ME.set(new AccountContext(account));
    }

    @Data
    public static class  Account{
        // token
        private String token;

        private Long id;

        private String name;

        private String ak;

        // 过期时间
        private LocalDateTime expired;

        private LocalDateTime createTime;

        private boolean del;

        private boolean temp;

        private boolean admin;

    }

}
