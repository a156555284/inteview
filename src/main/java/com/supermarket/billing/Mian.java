package com.supermarket.billing;

import com.supermarket.billing.enums.FruitType;
import com.supermarket.billing.model.Customer;
import com.supermarket.billing.model.SuperMarket;
import com.supermarket.billing.strategy.FullReductionStrategy;
import com.supermarket.billing.strategy.NoPromotionStrategy;
import com.supermarket.billing.strategy.StrawberryDiscountStrategy;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 超市计费系统主类
 * 演示不同促销策略下的购物场景
 */
public class Mian {

    /**
     * 主方法，演示不同促销策略下的购物场景
     * 1. 无促销策略
     * 2. 草莓8折促销
     * 3. 满100减10促销
     *
     * @param args 命令行参数（未使用）
     */
    public static void main(String[] args) {
        //初始化超市，刚开业没有优惠
        SuperMarket supermarket = new SuperMarket(new NoPromotionStrategy());

        //1、顾客A购买苹果、草莓
        buyFruits("A", supermarket);

        //2、顾客B购买苹果、草莓、芒果
        buyFruits("B", supermarket);

        //3、超市做促销活动，草莓限时打 8 折。
        supermarket.addPromotionStrategy(new StrawberryDiscountStrategy());
//        System.out.println("====================超市做促销活动，草莓限时打 8 折====================");
        buyFruits("C", supermarket);

        //4、促销活动效果明显，超市继续加大促销力度，购物满 100 减 10 块。
//        System.out.println("====================超市继续加大促销力度，购物满 100 减 10 块====================");
        supermarket.addPromotionStrategy(new FullReductionStrategy());
        buyFruits("D", supermarket);

    }

    /**
     * 模拟顾客购买水果
     * 顾客A只购买苹果和草莓，其他顾客购买苹果、草莓和芒果
     * 购买数量为随机生成
     *
     * @param customName 顾客名称
     * @param supermarket 超市对象
     */
    private static void buyFruits(String customName, SuperMarket supermarket) {
        Customer customer = new Customer(customName, supermarket);
        customer.addItem(supermarket.getFruitItem(FruitType.APPLE, ThreadLocalRandom.current().nextInt(100)));
        customer.addItem(supermarket.getFruitItem(FruitType.STRAWBERRY, ThreadLocalRandom.current().nextInt(100)));
        if (!"A".equals(customName)) {
            customer.addItem(supermarket.getFruitItem(FruitType.MANGO, ThreadLocalRandom.current().nextInt(100)));
        }
        System.out.println(customer);
    }

}
