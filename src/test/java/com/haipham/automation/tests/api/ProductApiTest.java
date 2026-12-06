package com.haipham.automation.tests.api;

import com.haipham.automation.api.ProductApi;
import com.haipham.automation.dataproviders.TestDataProviders;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

@Epic("REST API")
@Feature("Products")
public class ProductApiTest extends BaseApiTest {

    private final ProductApi productApi = new ProductApi();

    @Test(description = "GET /productsList returns all products with id, name, price and brand")
    @Severity(SeverityLevel.BLOCKER)
    public void getAllProducts() {
        Response response = productApi.getAllProducts();
        JsonPath json = assertResponseCode(response, 200);

        List<Map<String, Object>> products = json.getList("products");
        assertFalse(products.isEmpty(), "Product list should not be empty");
        for (Map<String, Object> product : products) {
            assertNotNull(product.get("id"), "id of " + product);
            assertNotNull(product.get("name"), "name of " + product);
            assertTrue(String.valueOf(product.get("price")).startsWith("Rs."), "price format of " + product);
            assertNotNull(product.get("brand"), "brand of " + product);
        }
        assertTrue(response.getTime() < 10000, "Response time should be under 10s, was " + response.getTime() + "ms");
    }

    @Test(description = "POST /productsList is not supported")
    @Severity(SeverityLevel.NORMAL)
    public void postToProductsListIsNotAllowed() {
        assertMessage(productApi.postToProductsList(), 405, "This request method is not supported.");
    }

    @Test(description = "GET /brandsList returns all brands")
    @Severity(SeverityLevel.CRITICAL)
    public void getAllBrands() {
        JsonPath json = assertResponseCode(productApi.getAllBrands(), 200);
        List<String> brands = json.getList("brands.brand");
        assertFalse(brands.isEmpty(), "Brand list should not be empty");
        assertTrue(brands.contains("Polo"), "Brands should contain 'Polo'");
    }

    @Test(description = "PUT /brandsList is not supported")
    @Severity(SeverityLevel.NORMAL)
    public void putToBrandsListIsNotAllowed() {
        assertMessage(productApi.putToBrandsList(), 405, "This request method is not supported.");
    }

    @Test(description = "POST /searchProduct returns matching products",
            dataProvider = "searchKeywords", dataProviderClass = TestDataProviders.class)
    @Severity(SeverityLevel.CRITICAL)
    public void searchProduct(String keyword) {
        JsonPath json = assertResponseCode(productApi.searchProduct(keyword), 200);
        assertFalse(json.getList("products").isEmpty(), "Search '" + keyword + "' should return products");
    }

    @Test(description = "POST /searchProduct without parameter returns 400")
    @Severity(SeverityLevel.NORMAL)
    public void searchProductWithoutParameter() {
        assertMessage(productApi.searchProductWithoutParameter(), 400,
                "Bad request, search_product parameter is missing in POST request.");
    }
}
