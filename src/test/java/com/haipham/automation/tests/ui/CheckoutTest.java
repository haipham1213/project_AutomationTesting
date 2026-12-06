package com.haipham.automation.tests.ui;

import com.haipham.automation.base.BaseTest;
import com.haipham.automation.models.PaymentCard;
import com.haipham.automation.models.User;
import com.haipham.automation.pages.CheckoutPage;
import com.haipham.automation.pages.LoginPage;
import com.haipham.automation.pages.PaymentPage;
import com.haipham.automation.utils.JsonDataReader;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import static org.testng.Assert.assertEquals;

@Epic("Web UI")
@Feature("Checkout")
public class CheckoutTest extends BaseTest {

    @Test(description = "Logged-in user places an order and pays by card (end-to-end)")
    @Severity(SeverityLevel.BLOCKER)
    @Description("User created via API -> login -> add product -> checkout -> verify address -> pay -> order confirmed.")
    public void placeOrderAsLoggedInUser() {
        User user = createUserViaApi();
        PaymentCard card = JsonDataReader.read("payment-card.json", PaymentCard.class);

        CheckoutPage checkout = new LoginPage(driver()).open()
                .login(user.getEmail(), user.getPassword())
                .header().goToProducts()
                .addProductToCart(1)
                .viewCartFromModal()
                .proceedToCheckout();

        String address = checkout.getDeliveryAddress();
        SoftAssert soft = new SoftAssert();
        soft.assertTrue(address.contains(user.getFirstName() + " " + user.getLastName()), "Delivery name: " + address);
        soft.assertTrue(address.contains(user.getAddress1()), "Delivery street: " + address);
        soft.assertTrue(address.contains(user.getCity()), "Delivery city: " + address);
        soft.assertTrue(address.contains(user.getCountry()), "Delivery country: " + address);
        soft.assertAll();

        PaymentPage payment = checkout
                .enterComment("Order created by automated test")
                .placeOrder()
                .pay(card);

        assertEquals(payment.getOrderPlacedTitle().toUpperCase(), "ORDER PLACED!");
        assertEquals(payment.getOrderConfirmationMessage(), "Congratulations! Your order has been confirmed!");
    }
}
