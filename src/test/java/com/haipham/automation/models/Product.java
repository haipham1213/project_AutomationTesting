package com.haipham.automation.models;

/** Product information shown on the product details page. */
public record Product(String name, String price, String category, String brand, String availability) {
}
