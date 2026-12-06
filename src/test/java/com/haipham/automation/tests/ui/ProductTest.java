package com.haipham.automation.tests.ui;

import com.haipham.automation.api.ProductApi;
import com.haipham.automation.base.BaseTest;
import com.haipham.automation.dataproviders.TestDataProviders;
import com.haipham.automation.models.Product;
import com.haipham.automation.pages.ProductDetailPage;
import com.haipham.automation.pages.ProductsPage;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.restassured.path.json.JsonPath;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;

@Epic("Web UI")
@Feature("Products")
public class ProductTest extends BaseTest {

    private final ProductApi productApi = new ProductApi();

    @Test(description = "'All Products' page lists the same number of products as the API")
    @Severity(SeverityLevel.CRITICAL)
    public void allProductsPageMatchesApi() {
        ProductsPage productsPage = new ProductsPage(driver()).open();
        List<String> uiNames = productsPage.getProductNames();
        List<String> apiNames = productApi.getAllProducts().jsonPath().getList("products.name");

        assertEquals(productsPage.getListTitle().toUpperCase(), "ALL PRODUCTS");
        assertFalse(uiNames.isEmpty(), "Product list should not be empty");
        assertEquals(uiNames.size(), apiNames.size(), "Number of products UI vs API");
    }

    @Test(description = "Search results on the UI match the search API",
            dataProvider = "searchKeywords", dataProviderClass = TestDataProviders.class)
    @Severity(SeverityLevel.CRITICAL)
    @Description("Searches a keyword on the UI and compares the result names with POST /api/searchProduct.")
    public void searchProductMatchesApi(String keyword) {
        ProductsPage productsPage = new ProductsPage(driver()).open().searchProduct(keyword);

        List<String> uiNames = productsPage.getProductNames().stream().sorted().toList();
        List<String> apiNames = productApi.searchProduct(keyword).jsonPath()
                .getList("products.name", String.class).stream().map(String::trim).sorted().toList();

        assertEquals(productsPage.getListTitle().toUpperCase(), "SEARCHED PRODUCTS");
        assertFalse(uiNames.isEmpty(), "Search '" + keyword + "' should return products");
        assertEquals(uiNames, apiNames, "Search results UI vs API for '" + keyword + "'");
    }

    @Test(description = "Product detail page shows the data returned by the API")
    @Severity(SeverityLevel.NORMAL)
    public void productDetailMatchesApi() {
        int productId = 1;
        Product ui = new ProductsPage(driver()).open().viewProduct(productId).getProduct();

        JsonPath api = productApi.getAllProducts().jsonPath();
        Map<String, Object> expected = api.getMap("products.find { it.id == " + productId + " }");
        String expectedCategory = api.getString("products.find { it.id == " + productId + " }.category.usertype.usertype")
                + " > " + api.getString("products.find { it.id == " + productId + " }.category.category");

        SoftAssert soft = new SoftAssert();
        soft.assertEquals(ui.name(), expected.get("name"), "Name");
        soft.assertEquals(ui.price(), expected.get("price"), "Price");
        soft.assertEquals(ui.brand(), expected.get("brand"), "Brand");
        soft.assertEquals(ui.category(), expectedCategory, "Category");
        soft.assertEquals(ui.availability(), "In Stock", "Availability");
        soft.assertAll();
    }

    @Test(description = "Product detail page opens directly by URL")
    @Severity(SeverityLevel.MINOR)
    public void openProductDetailByUrl() {
        Product product = new ProductDetailPage(driver()).open(2).getProduct();

        assertFalse(product.name().isBlank(), "Product name");
        assertFalse(product.price().isBlank(), "Product price");
    }
}
