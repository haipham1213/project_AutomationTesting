package com.haipham.automation.tests.api;

import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;

import static org.testng.Assert.assertEquals;

/**
 * Helpers shared by API tests.
 * Note: this API always answers HTTP 200; the real status is in the "responseCode" field of the body.
 */
public abstract class BaseApiTest {

    protected JsonPath assertResponseCode(Response response, int expectedCode) {
        assertEquals(response.getStatusCode(), 200, "HTTP status");
        JsonPath json = response.jsonPath();
        assertEquals(json.getInt("responseCode"), expectedCode, "responseCode in body: " + response.asString());
        return json;
    }

    protected void assertMessage(Response response, int expectedCode, String expectedMessage) {
        JsonPath json = assertResponseCode(response, expectedCode);
        assertEquals(json.getString("message"), expectedMessage, "message in body");
    }
}
