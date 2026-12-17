package com.rbdip.bookstore.order;

import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
class OrderConfirmation {

    // The training application simulates email delivery in the console.
    void send(final Order order, final BigDecimal total) {
        System.out.printf("[email] Dear %s, your order #%d for %s has been placed.%n",
                order.getCustomerFullName(), order.getId(), total);
    }
}
