package com.haipham.automation.models;

/** One row of the cart table, as read from the UI. Prices are in rupees (the "Rs. " prefix is removed). */
public record CartItem(int productId, String name, int price, int quantity, int total) {
}
