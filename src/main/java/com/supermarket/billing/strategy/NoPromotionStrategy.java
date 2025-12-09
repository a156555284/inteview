package com.supermarket.billing.strategy;

import com.supermarket.billing.constants.Constants;
import com.supermarket.billing.model.FruitItem;
import com.supermarket.billing.model.PromotionResult;
import lombok.Getter;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 无促销策略
 */
@Getter
public class NoPromotionStrategy implements PromotionStrategy {

    /**策略优先级 值越小越优先执行**/
    public final Integer priority = 1000;
    /**策略名**/
    private final String strategyName = Constants.NO_PROMOTION_NAME;

    @Override
    public List<PromotionResult> applyPromotion(List<PromotionResult> results) {

        if (results == null || results.isEmpty()) {
            return Collections.emptyList();
        }

        results.forEach(result -> {
            result.getStrategyList().add(this);
        });

        return results;
    }
}