package com.supermarket.billing.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import com.supermarket.billing.constants.Constants;

import java.math.BigDecimal;

/**
 * 水果类型枚举
 * 定义超市销售的水果种类及其单价
 */
@Getter
@AllArgsConstructor
public enum FruitType {
    APPLE("Apple", Constants.APPLE_PRICE),
    STRAWBERRY("Strawberry", Constants.STRAWBERRY_PRICE),
    MANGO("Mango", Constants.MANGO_PRICE);

    private final String name;
    private final BigDecimal price;


}