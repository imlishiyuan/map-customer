package cn.lishiyuan.mapcustomer.utils;

import org.apache.commons.lang3.RandomStringUtils;

public class StringGenerator {
    private static final  String NICK_PREFIX = "用户_";
    private static final  String CUSTOMER_PREFIX = "customer_";

    public static String generateNick() {
        return NICK_PREFIX + RandomStringUtils.randomAlphanumeric(6);
    }

    public static String generateCustomer() {
        return CUSTOMER_PREFIX + RandomStringUtils.randomAlphanumeric(6);
    }
}
