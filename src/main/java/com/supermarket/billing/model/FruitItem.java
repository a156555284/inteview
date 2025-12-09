package com.supermarket.billing.model;

import com.supermarket.billing.constants.Constants;
import lombok.AllArgsConstructor;
import lombok.Getter;
import com.supermarket.billing.enums.FruitType;

import java.math.BigDecimal;

/**
 * 水果购买项
 */
@Getter
@AllArgsConstructor
public class FruitItem {
    /** 水果类型 */
    private final FruitType fruitType;
    /** 水果名称 */
    private final String name;
    /** 购买重量（斤） */
    private final int weight;
    /** 原价单价 */
    private final BigDecimal originalPrice;

    /**
     * 构造函数，创建水果购买项
     * 如果重量小于等于0，自动设置为0
     *
     * @param fruitType 水果类型
     * @param weight 购买重量（斤）
     */
    public FruitItem(FruitType fruitType, int weight) {
        if (weight <= 0){
            weight = 0;
        }
        this.fruitType = fruitType;
        this.name = fruitType.getName();
        this.weight = weight;
        this.originalPrice = fruitType.getPrice();
    }

    /**
     * 计算原价总金额
     */
    public BigDecimal calculateOriginalTotal() {
        return originalPrice.multiply(BigDecimal.valueOf(weight))
                .setScale(Constants.SCALE_TWO, Constants.ROUNDING_MODE);
    }

}