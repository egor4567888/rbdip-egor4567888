package com.rbdip.bookstore.order;

import com.rbdip.bookstore.product.Product;
import com.rbdip.bookstore.product.ProductRepository;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
class OrderValidator {

    private final ProductRepository products;

    OrderValidator(final ProductRepository products) {
        this.products = products;
    }

    record Item(Product product, int quantity) {
        PricingCalculator.LineItem toLineItem() {
            return new PricingCalculator.LineItem(product.getPrice(), quantity);
        }
    }

    List<Item> validateAndResolve(final CreateOrderRequest request) {
        requireText(request.customerFullName(), "customerFullName");
        requireText(request.customerAddress(), "customerAddress");
        if (request.items() == null || request.items().isEmpty()) {
            throw new IllegalArgumentException("order must contain at least one item");
        }
        return request.items().stream().map(this::resolve).toList();
    }

    private static void requireText(final String value, final String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
    }

    private Item resolve(final CreateOrderRequest.Item item) {
        final Product product = products.findById(item.productId())
                .orElseThrow(() -> new IllegalArgumentException("product " + item.productId() + " not found"));
        final int quantity = item.quantity() == null ? 1 : item.quantity();
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
        return new Item(product, quantity);
    }
}
