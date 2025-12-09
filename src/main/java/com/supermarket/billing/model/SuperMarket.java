package com.supermarket.billing.model;

import com.supermarket.billing.enums.FruitType;
import com.supermarket.billing.service.SupermarketBillingService;
import com.supermarket.billing.strategy.NoPromotionStrategy;
import com.supermarket.billing.strategy.PromotionStrategy;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 超市实体类
 * 管理促销策略和提供商品购买服务
 */
@Data
public class SuperMarket {

    /**营销策略列表**/
    private final List<PromotionStrategy> promotionStrategy = new ArrayList<>();
    /**超市计费服务类**/
    private final SupermarketBillingService billingService = new SupermarketBillingService();

    /**
     * 无参构造函数
     * 使用无促销策略初始化超市
     */
    public SuperMarket(){
        this(new NoPromotionStrategy());
    }

    /**
     * 构造函数，使用单个促销策略初始化超市
     *
     * @param promotionStrategy 初始促销策略
     */
    public SuperMarket(PromotionStrategy promotionStrategy){
        this.promotionStrategy.add(promotionStrategy);
    }
    /**
     * 构造函数，使用促销策略列表初始化超市
     *
     * @param promotionStrategy 初始促销策略列表
     */
    public SuperMarket(List<PromotionStrategy> promotionStrategy){
        this.promotionStrategy.addAll(promotionStrategy);
    }


    /**
     * 新增优惠策略
     *
     * @param strategy 要添加的促销策略
     */
    public void addPromotionStrategy(PromotionStrategy strategy) {
        promotionStrategy.add(strategy);
    }

    /**
     * 应用优惠策略，并计算最终价格
     * @param items 购物项列表
     * @return 应付总价
     */
    public BigDecimal applyPromotion(List<FruitItem> items) {
        return billingService.applyPromotion(items, promotionStrategy );
    }


    /**
     * 购买水果（重量为0，用于某些特殊场景）
     * @param fruitType 水果类型
     * @return 水果购买项实例（重量为0）
     */
    public FruitItem getFruitItem(FruitType fruitType) {
        return new FruitItem(fruitType, 0);
    }

    /**
     * 购买水果
     * @param fruitType 水果类型
     * @param weight 购买重量（斤）
     * @return 水果购买项实例
     */
    public FruitItem getFruitItem(FruitType fruitType, int weight) {
        return new FruitItem(fruitType, weight);
    }
}
