package com.supermarket.billing.constants;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 水果价格常量类
 */
public class Constants {
    /**初始化苹果单价**/
    public static final BigDecimal APPLE_PRICE = BigDecimal.valueOf(8);
    /**初始化草莓单价**/
    public static final BigDecimal STRAWBERRY_PRICE = BigDecimal.valueOf(13);
    /**初始化芒果单价**/
    public static final BigDecimal MANGO_PRICE = BigDecimal.valueOf(20);

    /**草莓打8折**/
    public static final double STRAWBERRY_DISCOUNT_RATE = 0.8;

    /**满100减10**/
    public static final int FULL_REDUCTION_THRESHOLD = 100;
    public static final int FULL_REDUCTION_AMOUNT = 10;


    /**保留两位小数**/
    public static final int SCALE_TWO = 2;
    /**保留10位小数**/
    public static final int SCALE_TEN = 10;
    /**四舍五入**/
    public static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

    //策略名称
    public static final String NO_PROMOTION_NAME = "无促销";
    public static final String STRAWBERRY_DISCOUNT_NAME = "草莓8折促销";
    public static final String FULL_REDUCTION_NAME = "满100减10";
}