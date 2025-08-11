package cn.lishiyuan.mapcustomer.utils;


/**
 * 位运算工具。定义 1 是 on与true，位置从0到31或者0到64,0位正负号不计
 * <br>
 * 十进制 -7 = 二进制 1000 0000 0000 0000 0000 0000 0000 0111
 * <br>
 * 十进制 7 = 二进制  0000 0000 0000 0000 0000 0000 0000 0111
 * <br>
 * >> 右移（补符号），>>> 无符号右移(补0)，<< 左移（相当于乘2）
 *
 * @author lee
 */
public class LeeBitUtils {

    /**
     * 判断在某个位是否是打开状态
     * @param num 数字position
     * @param position 位置
     * @return 返回是否打开
     */
    public static boolean isOn(int num,int position){
        // 不支持负数
        if(num < 0){
            return false;
        }
        // 超长了
        if(position > 30 || position < 0){
            return false;
        }

        return ((num >>> position) & 1) == 1;
    }

    /**
     * 某个位是否为关闭状态
     * @param num 数字
     * @param position 位置
     * @return 返回是否关闭
     */
    public static boolean isOff(int num,int position){
        return !isOn(num,position);
    }

    public static boolean isTrue(int num,int position){
        return isOn(num,position);
    }


    public static boolean isFalse(int num,int position){
        return !isTrue(num,position);
    }


    /**
     * 将某个位设置打开状态
     * @param num 数字
     * @param position 位置
     * @return 返回打开后的值
     */
    public static int turnOn(int num,int position){
        // 不支持负数
        if(num < 0){
            return num;
        }
        // 超长了
        if(position > 30 || position < 0){
            return num;
        }
        return num | (1 << position);
    }

    /**
     * 将某个位设置为关闭状态
     * @param num 数字
     * @param position 位置
     * @return 返回关闭后的值
     */
    public static int turnOff(int num,int position){
        // 不支持负数
        if(num < 0){
            return num;
        }
        // 超长了
        if(position > 30 || position < 0){
            return num;
        }
        return num & ~(1 << position);
    }

    public static int setTrue(int num,int position){
        return turnOn(num,position);
    }


    public static int setFalse(int num,int position){
        return turnOff(num,position);
    }

    /**
     * 判断在某个位是否是打开状态
     * @param num 数字
     * @param position 位置
     * @return 返回是否打开
     */
    public static boolean isOn(long num,int position){
        // 不支持负数
        if(num < 0){
            return false;
        }
        // 超长了
        if(position > 62 || position < 0){
            return false;
        }
        return ((num >>> position) & 1) == 1;
    }

    /**
     * 某个位是否为关闭状态
     * @param num 数字
     * @param position 位置
     * @return 返回是否打开
     */
    public static boolean isOff(long num,int position){
        return !isOn(num,position);
    }

    public static boolean isTrue(long num,int position){
        return isOn(num,position);
    }


    public static boolean isFalse(long num,int position){
        return !isTrue(num,position);
    }

    /**
     * 将某个位设置打开状态
     * @param num 数字
     * @param position 位置
     * @return 返回打开后的值
     */
    public static long turnOn(long num,int position){
        // 不支持负数
        if(num < 0){
            return num;
        }
        // 超长了
        if(position > 62 || position < 0){
            return num;
        }
        return num | (1L << position);
    }

    /**
     * 将某个位设置为关闭状态
     * @param num 数字
     * @param position 位置
     * @return 返回关闭后的值
     */
    public static long turnOff(long num,int position){
        // 不支持负数
        if(num < 0){
            return num;
        }
        // 超长了
        if(position > 62 || position < 0){
            return num;
        }
        return num & ~(1L << position);
    }

    public static long setTrue(long num,int position){
        return turnOn(num,position);
    }


    public static long setFalse(long num,int position){
        return turnOff(num,position);
    }



}