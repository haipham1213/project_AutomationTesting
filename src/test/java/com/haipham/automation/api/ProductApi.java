package com.haipham.automation.api;

import io.qameta.allure.Step;
import io.restassured.response.Response;

/** Endpoints: /productsList, /brandsList, /searchProduct */
public class ProductApi extends ApiClient {

    @Step("GET /productsList")
    public Response getAllProducts() {
        return request().get("/productsList");
    }

    @Step("POST /productsList (method not allowed)")
    public Response postToProductsList() {
        return request().post("/productsList");
    }

    @Step("GET /brandsList")
    public Response getAllBrands() {
        return request().get("/brandsList");
    }

    @Step("PUT /brandsList (method not allowed)")
    public Response putToBrandsList() {
        return request().put("/brandsList");
    }

    @Step("POST /searchProduct with search_product='{keyword}'")
    public Response searchProduct(String keyword) {
        return request().formParam("search_product", keyword).post("/searchProduct");
    }

    @Step("POST /searchProduct without search_product parameter")
    public Response searchProductWithoutParameter() {
        return request().post("/searchProduct");
    }
}
