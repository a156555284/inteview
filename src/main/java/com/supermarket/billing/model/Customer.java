package com.supermarket.billing.model;

import lombok.Getter;

import java.math.BigDecimal;
import java.util.stream.Collectors;

/**
 * 客户
 */
@Getter
public class Customer {

    /**客户姓名**/
    private final String customName;
    /**购物车**/
    public final ShoppingCart shoppingCart;

    /**
     * 构造函数，创建顾客对象
     *
     * @param customName 顾客姓名
     * @param supermarket 超市对象
     */
    public Customer(String customName, SuperMarket supermarket) {
        this.customName = customName;
        shoppingCart = new ShoppingCart(supermarket);
    }


    /**
     * 计算当前用户购物车的总价格
     *
     * @return 购物车总价格（含促销优惠）
     */
    public BigDecimal calculateTotal() {
        return shoppingCart.calculateTotal();
    }

    /**
     * 添加商品项到购物车
     *
     * @param item 要添加的水果商品项
     */
    public void addItem(FruitItem item) {
        shoppingCart.addItem(item);
    }


    /**
     * 返回顾客购物信息字符串
     * 格式：顾客:{姓名}购买了 {商品1} 和 {商品2}，花费 {总价}元。
     *
     * @return 顾客购物信息字符串
     */
    @Override
    public String toString() {
        String itemsInfo = shoppingCart.getItems().stream()
                .map(item -> String.format("%s斤%s(原价:%.2f元/斤)",
                        item.getWeight(),
                        item.getName(),
                        item.getFruitType().getPrice().doubleValue()))
                .collect(Collectors.joining(" 和 "));

        return String.format("顾客:%s购买了 %s，花费 %s元。",
                customName, itemsInfo, calculateTotal());
    }
}
