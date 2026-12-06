package com.haipham.automation.api;

import com.haipham.automation.config.ConfigReader;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.parsing.Parser;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

/**
 * Base class of the API layer (the "page objects" of the API tests).
 * Every request is attached to the Allure report through the AllureRestAssured filter.
 */
public abstract class ApiClient {

    static {
        // automationexercise.com returns JSON with "Content-Type: text/html", so tell RestAssured to parse it as JSON.
        RestAssured.registerParser("text/html", Parser.JSON);
    }

    private static final RequestSpecification BASE_SPEC = new RequestSpecBuilder()
            .setBaseUri(ConfigReader.apiBaseUrl())
            .addFilter(new AllureRestAssured())
            .log(LogDetail.URI)
            .build();

    protected RequestSpecification request() {
        return given().spec(BASE_SPEC);
    }
}
