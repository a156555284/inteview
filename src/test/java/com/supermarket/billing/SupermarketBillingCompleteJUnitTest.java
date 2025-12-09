package com.supermarket.billing;

import com.supermarket.billing.constants.Constants;
import com.supermarket.billing.enums.FruitType;
import com.supermarket.billing.model.Customer;
import com.supermarket.billing.model.SuperMarket;
import com.supermarket.billing.strategy.FullReductionStrategy;
import com.supermarket.billing.strategy.NoPromotionStrategy;
import com.supermarket.billing.strategy.StrawberryDiscountStrategy;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 超市计费系统完整JUnit测试类
 */
@DisplayName("超市计费系统完整测试")
public class SupermarketBillingCompleteJUnitTest {

    // ==================== 1. 基础场景测试（4个）====================

    @Test
    @DisplayName("场景1：顾客A - 购买苹果和草莓（无促销）")
    public void test01_CustomerA() {
        SuperMarket market = new SuperMarket(new NoPromotionStrategy());
        Customer customerA = new Customer("CustomerA", market);
        customerA.addItem(market.getFruitItem(FruitType.APPLE, 5));
        customerA.addItem(market.getFruitItem(FruitType.STRAWBERRY, 3));

        //校验
        BigDecimal appleSum = FruitType.APPLE.getPrice().multiply(BigDecimal.valueOf(5));
        BigDecimal strawberrySum = FruitType.STRAWBERRY.getPrice().multiply(BigDecimal.valueOf(3));
        BigDecimal expected = appleSum.add(strawberrySum).setScale(Constants.SCALE_TWO, Constants.ROUNDING_MODE);
        assertEquals(expected, customerA.calculateTotal());
    }

    @Test
    @DisplayName("场景2：顾客B - 购买苹果、草莓和芒果（无促销）")
    public void test02_CustomerB() {
        SuperMarket market = new SuperMarket(new NoPromotionStrategy());
        Customer customerB = new Customer("CustomerB", market);
        customerB.addItem(market.getFruitItem(FruitType.APPLE, 3));
        customerB.addItem(market.getFruitItem(FruitType.STRAWBERRY, 2));
        customerB.addItem(market.getFruitItem(FruitType.MANGO, 1));

        //校验
        BigDecimal appleSum = FruitType.APPLE.getPrice().multiply(BigDecimal.valueOf(3));
        BigDecimal strawberrySum = FruitType.STRAWBERRY.getPrice().multiply(BigDecimal.valueOf(2));
        BigDecimal mangoSum = FruitType.MANGO.getPrice().multiply(BigDecimal.valueOf(1));
        BigDecimal expected = appleSum
                .add(strawberrySum)
                .add(mangoSum)
                .setScale(Constants.SCALE_TWO, Constants.ROUNDING_MODE);
        assertEquals(expected, customerB.calculateTotal());
    }

    @Test
    @DisplayName("场景3：顾客C - 草莓限时8折")
    public void test03_CustomerC() {
        SuperMarket market = new SuperMarket(new StrawberryDiscountStrategy());
        Customer customerC = new Customer("CustomerC", market);
        customerC.addItem(market.getFruitItem(FruitType.APPLE, 5));
        customerC.addItem(market.getFruitItem(FruitType.STRAWBERRY, 5));
        customerC.addItem(market.getFruitItem(FruitType.MANGO, 1));

        //校验
        BigDecimal appleSum = FruitType.APPLE.getPrice().multiply(BigDecimal.valueOf(5));
        BigDecimal strawberrySum = FruitType.STRAWBERRY.getPrice().multiply(BigDecimal.valueOf(0.8)).multiply(BigDecimal.valueOf(5));
        BigDecimal mangoSum = FruitType.MANGO.getPrice().multiply(BigDecimal.valueOf(1));
        BigDecimal expected = appleSum
                .add(strawberrySum)
                .add(mangoSum)
                .setScale(Constants.SCALE_TWO, Constants.ROUNDING_MODE);
        assertEquals(expected, customerC.calculateTotal());
    }

    @Test
    @DisplayName("场景4：顾客D - 草莓8折 + 满100减10")
    public void test04_CustomerD() {
        SuperMarket market = new SuperMarket(
                Arrays.asList(new StrawberryDiscountStrategy(), new FullReductionStrategy())
        );
        Customer customerD = new Customer("CustomerD", market);
        customerD.addItem(market.getFruitItem(FruitType.APPLE, 10));
        customerD.addItem(market.getFruitItem(FruitType.STRAWBERRY, 10));
        customerD.addItem(market.getFruitItem(FruitType.MANGO, 5));
        assertEquals(new BigDecimal("264.00"), customerD.calculateTotal());

        //校验
        BigDecimal appleSum = FruitType.APPLE.getPrice().multiply(BigDecimal.valueOf(10));
        BigDecimal strawberrySum = FruitType.STRAWBERRY.getPrice().multiply(BigDecimal.valueOf(0.8)).multiply(BigDecimal.valueOf(10));
        BigDecimal mangoSum = FruitType.MANGO.getPrice().multiply(BigDecimal.valueOf(5));
        BigDecimal sum = appleSum
                .add(strawberrySum)
                .add(mangoSum)
                .setScale(Constants.SCALE_TWO, Constants.ROUNDING_MODE);

        BigDecimal fullTimes = sum.divide(BigDecimal.valueOf(100), 0, RoundingMode.DOWN);
        BigDecimal expected = sum.subtract(fullTimes.multiply(BigDecimal.valueOf(10))).setScale(Constants.SCALE_TWO, Constants.ROUNDING_MODE);
        assertEquals(expected, customerD.calculateTotal());
    }

    // ==================== 2. 满100减10边界测试====================

    @Test
    @DisplayName("边界测试：100元（满100减10，减一次）")
    public void test5_Boundary_100() {
        SuperMarket market = new SuperMarket(new FullReductionStrategy());
        Customer customer = new Customer("Customer100", market);
        customer.addItem(market.getFruitItem(FruitType.MANGO, 5)); // 5 * 20 = 100
        assertEquals(new BigDecimal("90.00"), customer.calculateTotal()); // 100 - 10 = 90
    }

    @Test
    @DisplayName("边界测试：199元（满100减10，只减一次）")
    public void test6_Boundary_199() {
        SuperMarket market = new SuperMarket(new FullReductionStrategy());
        Customer customer = new Customer("Customer199", market);
        customer.addItem(market.getFruitItem(FruitType.MANGO, 8)); // 20 * 8 = 160
        customer.addItem(market.getFruitItem(FruitType.STRAWBERRY, 3)); // 13 * 3 = 39
        BigDecimal actual = customer.calculateTotal(); // 199-10=189
        assertEquals(new BigDecimal("189.00"), actual);
    }

    @Test
    @DisplayName("边界测试：恰好200元（满100减10，减两次）")
    public void test7_Boundary_200() {
        SuperMarket market = new SuperMarket(new FullReductionStrategy());
        Customer customer = new Customer("Customer200", market);
        customer.addItem(market.getFruitItem(FruitType.MANGO, 10)); // 200
        assertEquals(new BigDecimal("180.00"), customer.calculateTotal());
    }

    @Test
    @DisplayName("边界测试：992元（满100减10，减九次）")
    public void test8_Boundary_992() {
        SuperMarket market = new SuperMarket(new FullReductionStrategy());
        Customer customer = new Customer("Customer992", market);
        customer.addItem(market.getFruitItem(FruitType.APPLE, 29)); // 29 * 8 = 240
        customer.addItem(market.getFruitItem(FruitType.STRAWBERRY, 20)); // 20 * 13 = 260
        customer.addItem(market.getFruitItem(FruitType.MANGO, 25)); // 30 * 20 = 500
        assertEquals(new BigDecimal("902.00"), customer.calculateTotal()); // 992 -90 = 902
    }

    // ==================== 3. 折扣精度测试（4个）====================

    @Test
    @DisplayName("折扣精度：1斤草莓打8折")
    public void test9() {
        SuperMarket market = new SuperMarket(new StrawberryDiscountStrategy());
        Customer customer = new Customer("test9", market);
        customer.addItem(market.getFruitItem(FruitType.STRAWBERRY, 1));
        assertEquals(new BigDecimal("10.40"), customer.calculateTotal());
    }

    @Test
    @DisplayName("折扣精度：3斤草莓打8折")
    public void test10() {
        SuperMarket market = new SuperMarket(new StrawberryDiscountStrategy());
        Customer customer = new Customer("test10", market);
        customer.addItem(market.getFruitItem(FruitType.STRAWBERRY, 3));
        assertEquals(new BigDecimal("31.20"), customer.calculateTotal());
    }

    @Test
    @DisplayName("折扣精度：混合购买小数精度")
    public void test11() {
        SuperMarket market = new SuperMarket(new StrawberryDiscountStrategy());
        Customer customer = new Customer("test11", market);
        customer.addItem(market.getFruitItem(FruitType.APPLE, 1)); // 8
        customer.addItem(market.getFruitItem(FruitType.STRAWBERRY, 1)); // 10.4
        customer.addItem(market.getFruitItem(FruitType.MANGO, 1)); // 20
        assertEquals(new BigDecimal("38.40"), customer.calculateTotal());
    }

    @Test
    @DisplayName("折扣精度：非草莓商品不打折")
    public void test12() {
        SuperMarket market = new SuperMarket(new StrawberryDiscountStrategy());
        Customer customer = new Customer("test12", market);
        customer.addItem(market.getFruitItem(FruitType.APPLE, 5));
        customer.addItem(market.getFruitItem(FruitType.MANGO, 2));
        assertEquals(new BigDecimal("80.00"), customer.calculateTotal()); // 40+40=80
    }

    // ==================== 4. 满减分摊测试（5个）====================

    @Test
    @DisplayName("满减分摊：单商品满减")
    public void test13() {
        SuperMarket market = new SuperMarket(new FullReductionStrategy());
        Customer customer = new Customer("test13", market);
        customer.addItem(market.getFruitItem(FruitType.MANGO, 5)); // 100
        assertEquals(new BigDecimal("90.00"), customer.calculateTotal());
    }

    @Test
    @DisplayName("满减分摊：两商品按比例分摊")
    public void test14() {
        SuperMarket market = new SuperMarket(new FullReductionStrategy());
        Customer customer = new Customer("test14", market);
        customer.addItem(market.getFruitItem(FruitType.APPLE, 10)); // 80
        customer.addItem(market.getFruitItem(FruitType.MANGO, 2)); // 40
        assertEquals(new BigDecimal("110.00"), customer.calculateTotal()); // 120-10=110
    }

    @Test
    @DisplayName("满减分摊：不同价格商品分摊")
    public void test15() {
        SuperMarket market = new SuperMarket(new FullReductionStrategy());
        Customer customer = new Customer("test15", market);
        customer.addItem(market.getFruitItem(FruitType.APPLE, 5)); // 40
        customer.addItem(market.getFruitItem(FruitType.MANGO, 3)); // 60
        assertEquals(new BigDecimal("90.00"), customer.calculateTotal()); // 100-10=90
    }

    @Test
    @DisplayName("满减分摊：多次满减分摊")
    public void test16() {
        SuperMarket market = new SuperMarket(new FullReductionStrategy());
        Customer customer = new Customer("test16", market);
        customer.addItem(market.getFruitItem(FruitType.APPLE, 20)); // 160
        customer.addItem(market.getFruitItem(FruitType.MANGO, 4)); // 80
        assertEquals(new BigDecimal("220.00"), customer.calculateTotal()); // 240-20=220
    }


    // ==================== 5. 草莓促销+满减 ====================


    @Test
    @DisplayName("草莓促销+满减：草莓打8折后满100减10")
    public void test17() {
        SuperMarket market = new SuperMarket(
                Arrays.asList(new StrawberryDiscountStrategy(), new FullReductionStrategy())
        );
        Customer customer = new Customer("test17", market);
        customer.addItem(market.getFruitItem(FruitType.STRAWBERRY, 10)); // 104
        assertEquals(new BigDecimal("94.00"), customer.calculateTotal());
    }

    @Test
    @DisplayName("草莓促销+满减：三商品按比例分摊")
    public void test18() {
        SuperMarket market = new SuperMarket(
                Arrays.asList(new StrawberryDiscountStrategy(), new FullReductionStrategy())
        );
        Customer customer = new Customer("test18", market);
        customer.addItem(market.getFruitItem(FruitType.APPLE, 5)); // 40
        customer.addItem(market.getFruitItem(FruitType.STRAWBERRY, 5)); // 52
        customer.addItem(market.getFruitItem(FruitType.MANGO, 1)); // 20
        assertEquals(new BigDecimal("102.00"), customer.calculateTotal()); // 112-10=102
    }

    // ==================== 5. 反例测试（6个）====================

    @Test
    @DisplayName("反例：购买0斤水果")
    public void test19() {
        SuperMarket market = new SuperMarket(new NoPromotionStrategy());
        Customer customer = new Customer("test19", market);
        customer.addItem(market.getFruitItem(FruitType.APPLE, 0));
        assertEquals(new BigDecimal("0.00"), customer.calculateTotal());
    }

    @Test
    @DisplayName("反例：空购物车")
    public void test20() {
        SuperMarket market = new SuperMarket(new NoPromotionStrategy());
        Customer customer = new Customer("test20", market);
        assertEquals(new BigDecimal("0.00"), customer.calculateTotal());
    }

    @Test
    @DisplayName("反例：所有商品都是0斤")
    public void test21() {
        SuperMarket market = new SuperMarket(new NoPromotionStrategy());
        Customer customer = new Customer("test21", market);
        customer.addItem(market.getFruitItem(FruitType.APPLE, 0));
        customer.addItem(market.getFruitItem(FruitType.STRAWBERRY, 0));
        customer.addItem(market.getFruitItem(FruitType.MANGO, 0));
        assertEquals(new BigDecimal("0.00"), customer.calculateTotal());
    }

    @Test
    @DisplayName("反例：打折后不满100（不满减）")
    public void test22() {
        SuperMarket market = new SuperMarket(
                Arrays.asList(new StrawberryDiscountStrategy(), new FullReductionStrategy())
        );
        Customer customer = new Customer("test22", market);
        customer.addItem(market.getFruitItem(FruitType.STRAWBERRY, 9)); // 93.6元
        assertEquals(new BigDecimal("93.60"), customer.calculateTotal());
    }


    @Test
    @DisplayName("反例：只有促销策略但无商品")
    public void test23() {
        SuperMarket market = new SuperMarket(
                Arrays.asList(new StrawberryDiscountStrategy(), new FullReductionStrategy())
        );
        Customer customer = new Customer("test23", market);
        assertEquals(new BigDecimal("0.00"), customer.calculateTotal());
    }

    @Test
    @DisplayName("反例：单个商品0斤+其他正常商品")
    public void test24() {
        SuperMarket market = new SuperMarket(new NoPromotionStrategy());
        Customer customer = new Customer("test24", market);
        customer.addItem(market.getFruitItem(FruitType.APPLE, 0));
        customer.addItem(market.getFruitItem(FruitType.STRAWBERRY, 2));
        assertEquals(new BigDecimal("26.00"), customer.calculateTotal());
    }

    // ==================== 6. 组合测试（3个）====================

    @Test
    @DisplayName("组合：只买苹果（不打折，满减）")
    public void test25() {
        SuperMarket market = new SuperMarket(
                Arrays.asList(new StrawberryDiscountStrategy(), new FullReductionStrategy())
        );
        Customer customer = new Customer("test25", market);
        customer.addItem(market.getFruitItem(FruitType.APPLE, 15)); // 120
        assertEquals(new BigDecimal("110.00"), customer.calculateTotal());
    }

    @Test
    @DisplayName("组合：只买草莓（打折，满减）")
    public void test26() {
        SuperMarket market = new SuperMarket(
                Arrays.asList(new StrawberryDiscountStrategy(), new FullReductionStrategy())
        );
        Customer customer = new Customer("test26", market);
        customer.addItem(market.getFruitItem(FruitType.STRAWBERRY, 10)); // 104
        assertEquals(new BigDecimal("94.00"), customer.calculateTotal());
    }

    @Test
    @DisplayName("组合：只买芒果（不打折，满减）")
    public void test27() {
        SuperMarket market = new SuperMarket(
                Arrays.asList(new StrawberryDiscountStrategy(), new FullReductionStrategy())
        );
        Customer customer = new Customer("test27", market);
        customer.addItem(market.getFruitItem(FruitType.MANGO, 6)); // 120
        assertEquals(new BigDecimal("110.00"), customer.calculateTotal());
    }

    // ==================== 7. 大数测试（3个）====================

    @Test
    @DisplayName("大数：100斤苹果")
    public void test28() {
        SuperMarket market = new SuperMarket(
                Arrays.asList(new StrawberryDiscountStrategy(), new FullReductionStrategy())
        );
        Customer customer = new Customer("test28", market);
        customer.addItem(market.getFruitItem(FruitType.APPLE, 100)); // 800
        assertEquals(new BigDecimal("720.00"), customer.calculateTotal()); // 800-80=720
    }

    @Test
    @DisplayName("大数：50斤草莓")
    public void test29() {
        SuperMarket market = new SuperMarket(
                Arrays.asList(new StrawberryDiscountStrategy(), new FullReductionStrategy())
        );
        Customer customer = new Customer("test29", market);
        customer.addItem(market.getFruitItem(FruitType.STRAWBERRY, 50)); // 520
        assertEquals(new BigDecimal("470.00"), customer.calculateTotal()); // 520-50=470
    }

    @Test
    @DisplayName("大数：30斤芒果")
    public void test30() {
        SuperMarket market = new SuperMarket(
                Arrays.asList(new StrawberryDiscountStrategy(), new FullReductionStrategy())
        );
        Customer customer = new Customer("test30", market);
        customer.addItem(market.getFruitItem(FruitType.MANGO, 30)); // 600
        assertEquals(new BigDecimal("540.00"), customer.calculateTotal()); // 600-60=540
    }
}