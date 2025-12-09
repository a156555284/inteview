package com.supermarket.billing.strategy;// ==================== 促销策略接口 ====================

import com.supermarket.billing.model.FruitItem;
import com.supermarket.billing.model.PromotionResult;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 促销策略接口
 */
public interface PromotionStrategy {
    /**
     * 应用促销策略
     * @param results 购买的水果项列表
     * @return 促销后的商品项列表
     */
    List<PromotionResult> applyPromotion(List<PromotionResult> results);

    /**
     * 获取促销策略优先级
     * @return 策略优先级
     */
    Integer getPriority();

    /**
     * 获取策略名
     */
    String getStrategyName();
}