package com.supermarket.billing.service;

import com.supermarket.billing.constants.Constants;
import com.supermarket.billing.model.FruitItem;
import com.supermarket.billing.model.PromotionResult;
import com.supermarket.billing.strategy.PromotionStrategy;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 超市计费服务类
 */
public class SupermarketBillingService {


    /**
     * 应用促销策略，并计算最终价格
     * 按照策略优先级顺序依次应用促销策略
     *
     * @param items 商品项列表
     * @param strategies 促销策略列表
     * @return 应用促销后的最终总价格
     */
    public BigDecimal applyPromotion(List<FruitItem> items, List<PromotionStrategy> strategies) {
        if (items == null || items.isEmpty()) {
            return BigDecimal.ZERO.setScale(Constants.SCALE_TWO, Constants.ROUNDING_MODE);
        }

        //商品项转换为促销结果对象
        List<PromotionResult> results = items.stream()
                .map(PromotionResult::new)
                .collect(Collectors.toList());

        strategies.sort(Comparator.comparingInt(PromotionStrategy::getPriority));
        for (PromotionStrategy strategy : strategies) {
            results = strategy.applyPromotion(results);
        }

        //汇总最终金额
        return results.stream()
                .map(PromotionResult::getFinalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(Constants.SCALE_TWO, Constants.ROUNDING_MODE);
    }

}