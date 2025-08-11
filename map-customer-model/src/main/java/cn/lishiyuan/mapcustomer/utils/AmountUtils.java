package cn.lishiyuan.mapcustomer.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 价格
 */
public class AmountUtils {

    // 保留两位小数
    public static final int SCALE = 2;
    // 四舍五入
    public static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;
    // 百分之20的服务费
    public static final BigDecimal DEFAULT_PLATFORM_RATE = new BigDecimal("0.20");
    // 信息费一元
    public static final BigDecimal DEFAULT_INFO_AMOUNT = new BigDecimal("1.00");
    // 分
    private static final BigDecimal CENT = new BigDecimal("100");

    public static final  BigDecimal ONE_CENT = BigDecimal.ONE;

    /**
     * 固定信息费用
     * @return
     */
    public static BigDecimal getInfoFee(){
        return DEFAULT_INFO_AMOUNT;
    }

    /**
     * 平台费率
     * @return
     */
    public static BigDecimal getPlatformFeeRate(){
        return  DEFAULT_PLATFORM_RATE;
    }


    public static BigDecimal calculateTotalFee(BigDecimal origin,BigDecimal rate){
        return getPlatformFee(origin,rate).add(origin).add(DEFAULT_INFO_AMOUNT).setScale(SCALE, ROUNDING_MODE);
    }

    public static BigDecimal calculateTotalFeeCent(BigDecimal origin,BigDecimal rate){
        return getPlatformFee(origin,rate).add(origin).add(DEFAULT_INFO_AMOUNT).setScale(SCALE, ROUNDING_MODE).multiply(CENT);
    }

    public static BigDecimal getPlatformFee(BigDecimal origin,BigDecimal rate){
        return  origin.multiply(rate).setScale(SCALE,ROUNDING_MODE);
    }

    /**
     * 折扣后金额
     * @return
     */
    public static BigDecimal discount(BigDecimal amount,BigDecimal discount){
        return amount.multiply(discount);
    }

    /**
     * 现金券后金额
     * @return
     */
    public static BigDecimal cash(BigDecimal amount,BigDecimal cash){
        return amount.subtract(cash);
    }


    /**
     * 计算总费用 元
     * @return
     */
    public static BigDecimal calculateDefaultTotalFee(BigDecimal origin){
        return calculateTotalFee(origin,DEFAULT_PLATFORM_RATE);
    }

    /**
     * 计算总费用 分
     * @return
     */
    public static BigDecimal calculateDefaultTotalFeeCent(BigDecimal origin){
        return calculateTotalFeeCent(origin,DEFAULT_PLATFORM_RATE);
    }

    /**
     * 平台费 (元)
     * @return
     */
    public static BigDecimal getPlatformFee(BigDecimal origin){
        return  getPlatformFee(origin,DEFAULT_PLATFORM_RATE);
    }

    /**
     * 转换成 分
     * @return
     */
    public static BigDecimal toCent(BigDecimal amount){
        return amount.multiply(CENT);
    }

    /**
     * 转换成 元
     * @return
     */
    public static BigDecimal toYuan(BigDecimal amount){
        return amount.divide(CENT,SCALE,ROUNDING_MODE);
    }

    public static BigDecimal calculateRefundFee(BigDecimal apply , BigDecimal payTotal , BigDecimal origin){
        return apply.divide(payTotal, SCALE, ROUNDING_MODE).multiply(origin);
    }

}
