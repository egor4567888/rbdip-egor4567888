package com.rbdip.bookstore.order;

import java.util.List;
import org.springframework.stereotype.Component;

@Component
class OrderWriter {

    private final OrderRepository orders;
    private final OrderItemRepository orderItems;

    OrderWriter(final OrderRepository orders, final OrderItemRepository orderItems) {
        this.orders = orders;
        this.orderItems = orderItems;
    }

    Order save(final CreateOrderRequest request, final List<OrderValidator.Item> items) {
        final Order order = orders.save(new Order(
                request.customerFullName(), request.customerAddress(), request.customerPhone(), "new"));
        for (final OrderValidator.Item item : items) {
            orderItems.save(new OrderItem(order.getId(), item.product().getName(),
                    item.product().getPrice(), item.quantity()));
        }
        return order;
    }
}
