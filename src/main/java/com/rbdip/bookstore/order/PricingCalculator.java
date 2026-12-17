package com.rbdip.bookstore.order;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class PricingCalculator {

    private static final int BULK_THRESHOLD = 10;
    private static final BigDecimal BULK_FACTOR = new BigDecimal("0.95");
    private static final BigDecimal VIP_FACTOR = new BigDecimal("0.9");
    private static final BigDecimal WHOLESALE_FACTOR = new BigDecimal("0.85");
    private static final BigDecimal COUPON_FACTOR = new BigDecimal("0.8");
    private static final BigDecimal LARGE_ORDER_THRESHOLD = new BigDecimal("1000");
    private static final BigDecimal LARGE_ORDER_FACTOR = new BigDecimal("0.98");

    public record LineItem(BigDecimal price, int quantity) {
        BigDecimal subtotal() {
            final BigDecimal amount = price.multiply(BigDecimal.valueOf(quantity));
            return quantity > BULK_THRESHOLD ? amount.multiply(BULK_FACTOR) : amount;
        }
    }

    public BigDecimal calculateOrderTotal(final List<LineItem> items, final String customerType,
                                          final String couponCode) {
        final BigDecimal subtotal = items.stream().map(LineItem::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        final BigDecimal discounted = subtotal.multiply(customerFactor(customerType));
        final BigDecimal total = applyCoupon(discounted, couponCode).max(BigDecimal.ZERO);
        final BigDecimal payable = total.compareTo(LARGE_ORDER_THRESHOLD) > 0
                ? total.multiply(LARGE_ORDER_FACTOR) : total;
        return payable.setScale(2, RoundingMode.HALF_UP);
    }

    private static BigDecimal customerFactor(final String type) {
        if ("vip".equals(type)) {
            return VIP_FACTOR;
        }
        return "wholesale".equals(type) ? WHOLESALE_FACTOR : BigDecimal.ONE;
    }

    private static BigDecimal applyCoupon(final BigDecimal amount, final String code) {
        if ("SAVE10".equals(code)) {
            return amount.subtract(BigDecimal.TEN);
        }
        return "SAVE20PERCENT".equals(code) ? amount.multiply(COUPON_FACTOR) : amount;
    }
}
