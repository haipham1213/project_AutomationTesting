package com.haipham.automation.utils;

public final class PriceUtils {

    private PriceUtils() {
    }

    /** "Rs. 1,500" -> 1500 */
    public static int parse(String priceText) {
        String digits = priceText.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) {
            throw new IllegalArgumentException("No number in price text: '" + priceText + "'");
        }
        return Integer.parseInt(digits);
    }
}
