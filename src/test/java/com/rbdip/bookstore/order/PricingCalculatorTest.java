package com.rbdip.bookstore.order;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.rbdip.bookstore.order.PricingCalculator.LineItem;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PricingCalculatorTest {

    private final PricingCalculator calculator = new PricingCalculator();

    @ParameterizedTest
    @CsvSource({
        "regular,   ,               100.00",
        "vip,       ,                90.00",
        "wholesale, ,                85.00",
        "unknown,   INVALID,        100.00",
        "vip,       SAVE10,          80.00",
        "wholesale, SAVE20PERCENT,   68.00",
        "VIP,       save10,         100.00"
    })
    void appliesCustomerDiscountBeforeCoupon(String type, String coupon, BigDecimal expected) {
        assertEquals(expected, calculator.calculateOrderTotal(List.of(item("100", 1)), type, coupon));
    }

    @ParameterizedTest
    @CsvSource({
        "10,       10,  100.00",
        "10,       11,  104.50",
        "999.99,    1,  999.99",
        "1000,      1, 1000.00",
        "1000.01,   1,  980.01",
        "0.005,     1,    0.01",
        "10,        0,    0.00",
        "10,       -1,    0.00",
        "-10,       1,    0.00"
    })
    void handlesThresholdsRoundingAndNonPositiveAmounts(String price, int quantity, BigDecimal expected) {
        assertEquals(expected, calculator.calculateOrderTotal(List.of(item(price, quantity)), null, null));
    }

    @Test
    void appliesBulkDiscountPerLineAndCouponOncePerOrder() {
        var items = List.of(item("10", 11), item("10", 10));
        assertEquals(new BigDecimal("194.50"), calculator.calculateOrderTotal(items, "regular", "SAVE10"));
    }

    @Test
    void checksLargeOrderThresholdAfterCoupon() {
        var items = List.of(item("1010", 1));
        assertEquals(new BigDecimal("1000.00"), calculator.calculateOrderTotal(items, null, "SAVE10"));
    }

    @Test
    void roundsOnlyAfterAddingAllLines() {
        var items = List.of(item("0.005", 1), item("0.005", 1));
        assertEquals(new BigDecimal("0.01"), calculator.calculateOrderTotal(items, null, null));
    }

    @Test
    void couponCannotMakeTotalNegative() {
        assertEquals(new BigDecimal("0.00"), calculator.calculateOrderTotal(List.of(item("5", 1)), null, "SAVE10"));
    }

    @Test
    void emptyOrderCostsZero() {
        assertEquals(new BigDecimal("0.00"), calculator.calculateOrderTotal(List.of(), null, null));
    }

    private static LineItem item(String price, int quantity) {
        return new LineItem(new BigDecimal(price), quantity);
    }
}
