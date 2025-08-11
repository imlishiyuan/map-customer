package cn.lishiyuan.mapcustomer.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TaskStatusEnum {

    RUNNING("running","正在处理"),

    FINISHED("finished","完成"),

    FAILED("failed","失败"),
    ;
    public final String code;
    public final String desc;

    public static TaskStatusEnum fromCode(String code){
        for (TaskStatusEnum value : TaskStatusEnum.values()) {
            if(value.code.equals(code)){
                return value;
            }
        }
        return null;
    }
}