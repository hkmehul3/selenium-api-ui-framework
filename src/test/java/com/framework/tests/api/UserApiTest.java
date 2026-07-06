package com.framework.tests.api;

import com.framework.api.base.BaseApiTest;
import com.framework.api.models.UserPayload;
import com.framework.utils.TestDataFactory;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

/**
 * API regression suite against https://reqres.in (public demo API), using
 * REST Assured as the code-based replacement for SoapUI. Groups let CI
 * run a fast "smoke" subset on every commit and the full "regression" set
 * on a schedule or before release.
 */
public class UserApiTest extends BaseApiTest {

    @Test(description = "GET a single user returns 200, matches schema, and has the expected id",
            groups = {"smoke", "regression"})
    public void getUser_returnsExpectedUserMatchingSchema() {
        Response response = apiClient.get("/users/2");

        response.then()
                .statusCode(200)
                .body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/user-schema.json"))
                .body("data.id", equalTo(2))
                .body("data.email", notNullValue());
    }

    @Test(description = "POST creates a new user and echoes back submitted fields",
            groups = {"smoke", "regression"})
    public void createUser_returnsCreatedUserWithId() {
        UserPayload payload = TestDataFactory.randomUser();

        Response response = apiClient.post("/users", payload);

        response.then().statusCode(201);
        Assert.assertEquals(response.jsonPath().getString("name"), payload.getName());
        Assert.assertEquals(response.jsonPath().getString("job"), payload.getJob());
        Assert.assertNotNull(response.jsonPath().getString("id"), "Expected an id to be generated");
    }

    @Test(description = "PUT updates an existing user's job field", groups = {"regression"})
    public void updateUser_returnsUpdatedFields() {
        UserPayload payload = new UserPayload("Jane Doe", "Senior QA Engineer");

        Response response = apiClient.put("/users/2", payload);

        response.then()
                .statusCode(200)
                .body("job", equalTo("Senior QA Engineer"));
    }

    @Test(description = "DELETE removes a user and returns 204", groups = {"regression"})
    public void deleteUser_returnsNoContent() {
        Response response = apiClient.delete("/users/2");
        response.then().statusCode(204);
    }

    @Test(description = "GET a non-existent user returns 404", groups = {"regression"})
    public void getUser_notFound_returns404() {
        Response response = apiClient.get("/users/9999");
        response.then().statusCode(404);
    }

    @Test(description = "Creating users with varied realistic data always returns 201",
            dataProvider = "userPayloads", groups = {"regression"})
    public void createUser_withVariousPayloads_succeeds(UserPayload payload) {
        Response response = apiClient.post("/users", payload);

        response.then().statusCode(201);
        Assert.assertEquals(response.jsonPath().getString("name"), payload.getName());
    }

    @DataProvider(name = "userPayloads")
    public Object[][] userPayloads() {
        return new Object[][]{
                {TestDataFactory.randomUser()},
                {TestDataFactory.randomUser()},
                {new UserPayload("O'Brien-Smith", "VP, Platform Engineering")},
                {new UserPayload("李雷", "软件工程师")}
        };
    }
}
