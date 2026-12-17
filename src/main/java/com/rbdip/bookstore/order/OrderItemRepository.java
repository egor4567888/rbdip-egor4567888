package com.rbdip.bookstore.order;

import com.rbdip.bookstore.purchase.PurchaseLookup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long>, PurchaseLookup {

    // В V1 у позиции есть только название товара, поэтому совпадение приблизительное.
    @Override
    @Query(value = """
            SELECT EXISTS (
                SELECT 1 FROM order_items i
                JOIN orders o ON o.id = i.order_id
                JOIN products p ON p.name = i.product_name
                WHERE p.id = :productId AND o.customer_full_name = :customerName
            )
            """, nativeQuery = true)
    boolean hasMatchingPurchase(@Param("productId") Long productId, @Param("customerName") String customerName);
}
