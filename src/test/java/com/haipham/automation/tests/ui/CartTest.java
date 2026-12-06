package com.haipham.automation.tests.ui;

import com.haipham.automation.base.BaseTest;
import com.haipham.automation.models.CartItem;
import com.haipham.automation.pages.CartPage;
import com.haipham.automation.pages.ProductsPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

@Epic("Web UI")
@Feature("Cart")
public class CartTest extends BaseTest {

    @Test(description = "Add two products to the cart and verify price, quantity and total")
    @Severity(SeverityLevel.CRITICAL)
    public void addProductsToCart() {
        CartPage cart = new ProductsPage(driver()).open()
                .addProductToCart(1)
                .continueShopping()
                .addProductToCart(2)
                .viewCartFromModal();

        List<CartItem> items = cart.getItems();
        assertEquals(items.size(), 2, "Number of products in cart");

        SoftAssert soft = new SoftAssert();
        for (CartItem item : items) {
            soft.assertEquals(item.quantity(), 1, "Quantity of " + item.name());
            soft.assertEquals(item.total(), item.price() * item.quantity(), "Total of " + item.name());
        }
        soft.assertAll();
    }

    @Test(description = "Quantity chosen on the product page is kept in the cart")
    @Severity(SeverityLevel.NORMAL)
    public void productQuantityInCart() {
        int productId = 3;
        int quantity = 4;

        CartPage cart = new ProductsPage(driver()).open()
                .viewProduct(productId)
                .setQuantity(quantity)
                .addToCart()
                .viewCartFromModal();

        CartItem item = cart.getItem(productId);
        assertEquals(item.quantity(), quantity, "Quantity");
        assertEquals(item.total(), item.price() * quantity, "Total = price x quantity");
    }

    @Test(description = "Removing the only product leaves the cart empty")
    @Severity(SeverityLevel.NORMAL)
    public void removeProductFromCart() {
        CartPage cart = new ProductsPage(driver()).open()
                .addProductToCart(1)
                .viewCartFromModal();
        assertEquals(cart.getItems().size(), 1, "Product should be in the cart");

        cart.removeProduct(1);

        assertTrue(cart.isCartEmpty(), "'Cart is empty!' message should be displayed");
    }

    @Test(description = "Guest must register or log in before checkout")
    @Severity(SeverityLevel.CRITICAL)
    public void guestCannotCheckout() {
        CartPage cart = new ProductsPage(driver()).open()
                .addProductToCart(1)
                .viewCartFromModal()
                .proceedToCheckoutAsGuest();

        assertEquals(cart.getCheckoutModalMessage(), "Register / Login account to proceed on checkout.");
    }
}
