package com.rbdip.bookstore.order;

import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final OrderValidator validator;
    private final PricingCalculator calculator;
    private final OrderWriter writer;
    private final OrderConfirmation confirmation;

    public OrderService(final OrderValidator validator, final PricingCalculator calculator,
                        final OrderWriter writer, final OrderConfirmation confirmation) {
        this.validator = validator;
        this.calculator = calculator;
        this.writer = writer;
        this.confirmation = confirmation;
    }

    @Transactional
    public Order createOrder(final CreateOrderRequest request) {
        final var items = validator.validateAndResolve(request);
        final BigDecimal total = calculator.calculateOrderTotal(
                items.stream().map(OrderValidator.Item::toLineItem).toList(),
                request.customerType(), request.couponCode());
        final Order order = writer.save(request, items);
        confirmation.send(order, total);
        return order;
    }
}
