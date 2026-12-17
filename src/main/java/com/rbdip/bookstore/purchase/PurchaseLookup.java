package com.rbdip.bookstore.purchase;

public interface PurchaseLookup {

    boolean hasMatchingPurchase(Long productId, String customerName);
}
