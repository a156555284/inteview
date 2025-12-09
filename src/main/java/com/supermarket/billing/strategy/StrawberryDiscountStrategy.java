package com.supermarket.billing.strategy;

import com.supermarket.billing.constants.Constants;
import com.supermarket.billing.enums.FruitType;
import com.supermarket.billing.model.PromotionResult;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

/**
 * 草莓打折促销策略(草莓8折促销)
 */
@Getter
public class StrawberryDiscountStrategy implements PromotionStrategy {

    /**策略优先级 值越小越优先执行**/
    public final Integer priority = 10;
    /**策略名**/
    private final String strategyName = Constants.STRAWBERRY_DISCOUNT_NAME;

    @Override
    public List<PromotionResult> applyPromotion(List<PromotionResult> results) {
        if (results == null || results.isEmpty()) {
            return Collections.emptyList();
        }

        for (PromotionResult result : results) {
            if (FruitType.STRAWBERRY.equals(result.getItem().getFruitType())) {
                // 计算折扣后单价
                BigDecimal discountedPrice = result.getItem().getOriginalPrice()
                        .multiply(BigDecimal.valueOf(Constants.STRAWBERRY_DISCOUNT_RATE))
                        .setScale(Constants.SCALE_TWO, Constants.ROUNDING_MODE);

                // 计算折扣后小计
                BigDecimal discountedSubtotal = discountedPrice
                        .multiply(BigDecimal.valueOf(result.getItem().getWeight()))
                        .setScale(Constants.SCALE_TWO, Constants.ROUNDING_MODE);

                // 更新促销结果
                result.setDiscountedUnitPrice(discountedPrice);
                result.setFinalPrice(discountedSubtotal);
                result.getStrategyList().add(this);
            }
        }

        return results;
    }
}
