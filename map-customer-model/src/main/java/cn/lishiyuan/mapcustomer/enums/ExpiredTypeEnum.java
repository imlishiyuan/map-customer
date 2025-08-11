package cn.lishiyuan.mapcustomer.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ExpiredTypeEnum {

    YEAR("y","年度"),

    MOUTH("m","月度"),

    ;
    public final String code;
    public final String desc;

    public static ExpiredTypeEnum fromCode(String code){
        for (ExpiredTypeEnum value : ExpiredTypeEnum.values()) {
            if(value.code.equals(code)){
                return value;
            }
        }
        return null;
    }
}