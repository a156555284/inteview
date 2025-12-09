package com.supermarket.billing.strategy;

import com.supermarket.billing.constants.Constants;
import com.supermarket.billing.model.FruitItem;
import com.supermarket.billing.model.PromotionResult;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.List;

/**
 * 满减促销策略(满100减少10)
 */
@Getter
public class FullReductionStrategy implements PromotionStrategy {


    /**策略优先级 值越小越优先执行**/
    public final Integer priority = 100;
    /**策略名**/
    private final String strategyName = Constants.FULL_REDUCTION_NAME;

    @Override
    public List<PromotionResult> applyPromotion(List<PromotionResult> results) {
        if (results == null || results.isEmpty()) {
            return Collections.emptyList();
        }

        //计算当前总金额（基于已折扣的金额）
        BigDecimal currentTotal = results.stream()
                .map(PromotionResult::getFinalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(Constants.SCALE_TWO, Constants.ROUNDING_MODE);

        //计算满减次数和总优惠金额
        BigDecimal threshold = BigDecimal.valueOf(Constants.FULL_REDUCTION_THRESHOLD);
        if (currentTotal.compareTo(threshold) < 0) {
            return results;
        }

        BigDecimal reductionTimes = currentTotal.divide(threshold, 0, RoundingMode.DOWN);
        BigDecimal totalReduction = BigDecimal.valueOf(Constants.FULL_REDUCTION_AMOUNT)
                .multiply(reductionTimes)
                .setScale(Constants.SCALE_TWO, Constants.ROUNDING_MODE);

        //按比例分摊优惠到各商品
        BigDecimal remainingReduction = totalReduction;
        for (int i = 0; i < results.size(); i++) {
            PromotionResult result = results.get(i);
            BigDecimal itemTotal = result.getFinalPrice();

            if (itemTotal.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            BigDecimal itemReduction;
            if (i == results.size() - 1) {
                //最后一个商品承担剩余优惠
                itemReduction = remainingReduction.min(itemTotal);
            } else {
                //按比例分摊
                itemReduction = totalReduction.multiply(itemTotal)
                        .divide(currentTotal, Constants.SCALE_TEN, RoundingMode.HALF_UP)
                        .setScale(Constants.SCALE_TWO, RoundingMode.DOWN);
                remainingReduction = remainingReduction.subtract(itemReduction).max(BigDecimal.ZERO);
            }

            BigDecimal newFinalPrice = itemTotal.subtract(itemReduction).max(BigDecimal.ZERO);
            result.setReductionAmount(itemReduction);
            result.setFinalPrice(newFinalPrice);
            result.getStrategyList().add(this);
        }

        return results;
    }

}