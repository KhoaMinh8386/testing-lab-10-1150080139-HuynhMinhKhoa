package com.jsonplaceholder.tests;

import com.jsonplaceholder.base.JsonPlaceholderBaseTest;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.*;

public class UserApiTest extends JsonPlaceholderBaseTest {

    @Test(description = "Test GET /users - Should return 10 users")
    @Description("Verify user list count and schema")
    public void testGetUsers_shouldReturn10Users() {
        Response response = userApi.getUsers();
        verifyUserList(response, 10);
    }

    @Test(description = "Test GET /users/1 - Should return valid user data")
    @Description("Verify user identity and nested address fields")
    public void testGetUserById_shouldReturnValidUserDetails() {
        Response response = userApi.getUserById(1);
        verifyUserDetails(response, 1);
    }

    @Step("Verify user list size {size} and JSON Schema")
    private void verifyUserList(Response response, int size) {
        response.then().spec(responseSpec)
            .statusCode(200)
            .body("size()", equalTo(size))
            .body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/UserListSchema.json"));
    }

    @Step("Verify user {id} details including nested address (city, zipcode)")
    private void verifyUserDetails(Response response, int id) {
        response.then().log().all()
            .spec(responseSpec)
            .statusCode(200)
            .body("id", equalTo(id))
            .body("address.city", notNullValue())
            .body("address.zipcode", notNullValue())
            .body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/UserSchema.json"));
    }
}
