package com.haipham.automation.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Card data for the practice payment page (test values only). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PaymentCard(String nameOnCard, String cardNumber, String cvc, String expiryMonth, String expiryYear) {
}
