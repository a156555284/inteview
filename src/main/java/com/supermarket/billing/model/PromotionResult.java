package com.supermarket.billing.model;

import com.supermarket.billing.strategy.PromotionStrategy;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 促销结果类
 * 记录每个商品项在促销计算过程中的各项价格信息
 */
@Data
@AllArgsConstructor
public class PromotionResult {
    /**原始商品项**/
    private final FruitItem item;
    /**原价**/
    private BigDecimal originalPrice;
    /**折扣后单价**/
    private BigDecimal discountedUnitPrice;
    /**满减分摊金额**/
    private BigDecimal reductionAmount;
    /**最终应付金额**/
    private BigDecimal finalPrice;
    /**适用促销策略**/
    private List<PromotionStrategy> strategyList;

    /**
     * 构造函数，根据商品项创建促销结果对象
     * 初始化各项价格信息，原价设为商品总价，最终价格初始化为原价
     *
     * @param item 商品项
     */
    public PromotionResult(FruitItem item) {
        this.item = item;
        this.originalPrice = item.calculateOriginalTotal();
        this.discountedUnitPrice = item.getOriginalPrice();
        this.reductionAmount = BigDecimal.ZERO;
        this.finalPrice = this.originalPrice;
        this.strategyList = new ArrayList<>();
    }
}
