package com.supermarket.billing.model;

import lombok.Getter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 购物车类
 */
public class ShoppingCart {

    /**所属超市**/
    private final SuperMarket supermarket;
    /**购物项列表**/
    @Getter
    private List<FruitItem> items = new ArrayList<>();

    /**
     * 构造函数
     * @param supermarket 所属超市对象
     */
    public ShoppingCart(SuperMarket supermarket) {
        this.supermarket = supermarket;
    }

    /**
     * 计算总价
     * @return 应付总价
     */
    public BigDecimal calculateTotal() {
        return supermarket.applyPromotion(items);
    }

    /**
     * 添加商品项到购物车
     *
     * @param item 要添加的水果商品项
     */
    public void addItem(FruitItem item) {
        items.add(item);
    }
}