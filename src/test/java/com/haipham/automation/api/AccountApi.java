package com.haipham.automation.api;

import com.haipham.automation.models.User;
import io.qameta.allure.Step;
import io.restassured.response.Response;

/** Endpoints: /createAccount, /updateAccount, /deleteAccount, /verifyLogin, /getUserDetailByEmail */
public class AccountApi extends ApiClient {

    @Step("POST /createAccount for {user}")
    public Response createAccount(User user) {
        return request().formParams(user.toApiForm()).post("/createAccount");
    }

    @Step("PUT /updateAccount for {user}")
    public Response updateAccount(User user) {
        return request().formParams(user.toApiForm()).put("/updateAccount");
    }

    @Step("DELETE /deleteAccount for '{email}'")
    public Response deleteAccount(String email, String password) {
        return request()
                .formParam("email", email)
                .formParam("password", password)
                .delete("/deleteAccount");
    }

    @Step("POST /verifyLogin for '{email}'")
    public Response verifyLogin(String email, String password) {
        return request()
                .formParam("email", email)
                .formParam("password", password)
                .post("/verifyLogin");
    }

    @Step("POST /verifyLogin without e-mail")
    public Response verifyLoginWithoutEmail(String password) {
        return request().formParam("password", password).post("/verifyLogin");
    }

    @Step("DELETE /verifyLogin (method not allowed)")
    public Response deleteVerifyLogin() {
        return request().delete("/verifyLogin");
    }

    @Step("GET /getUserDetailByEmail?email={email}")
    public Response getUserDetailByEmail(String email) {
        return request().queryParam("email", email).get("/getUserDetailByEmail");
    }
}
