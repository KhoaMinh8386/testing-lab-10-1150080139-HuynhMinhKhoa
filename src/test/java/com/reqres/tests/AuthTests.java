package com.reqres.tests;

import io.restassured.response.Response;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class AuthTests extends ApiBaseTest {

    @Test(description = "Test 1: Login thành công")
    public void testLoginSuccess() {
        Map<String, String> body = new HashMap<>();
        body.put("email", "eve.holt@reqres.in");
        body.put("password", "cityslicka");

        given()
            .spec(requestSpec)
            .body(body)
        .when()
            .post("/api/login")
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .body("token", notNullValue())
            .body("token", not(emptyString()));
    }

    @Test(description = "Test 4: Register thành công")
    public void testRegisterSuccess() {
        Map<String, String> body = new HashMap<>();
        body.put("email", "eve.holt@reqres.in");
        body.put("password", "pistol");

        given()
            .spec(requestSpec)
            .body(body)
        .when()
            .post("/api/register")
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .body("id", notNullValue())
            .body("token", notNullValue());
    }

    @Test(description = "Test 5: Register thiếu password")
    public void testRegisterMissingPassword() {
        Map<String, String> body = new HashMap<>();
        body.put("email", "sydney@fife");

        given()
            .spec(requestSpec)
            .body(body)
        .when()
            .post("/api/register")
        .then()
            .spec(responseSpec)
            .statusCode(400)
            .body("error", equalTo("Missing password"));
    }

    @DataProvider(name = "loginScenarios")
    public Object[][] loginScenarios() {
        return new Object[][]{
            {"eve.holt@reqres.in", "cityslicka", 200, null},
            {"eve.holt@reqres.in", "", 400, "Missing password"},
            {"", "cityslicka", 400, "Missing email or username"},
            {"notexist@reqres.in", "wrongpass", 400, "user not found"},
            {"invalid-email", "pass123", 400, "user not found"}
        };
    }

    @Test(dataProvider = "loginScenarios", description = "Test Login với DataProvider")
    public void testLoginWithDDT(String email, String password, int expectedStatus, String expectedError) {
        Map<String, String> body = new HashMap<>();
        if (!email.isEmpty()) body.put("email", email);
        if (!password.isEmpty()) body.put("password", password);

        Response response = given()
            .spec(requestSpec)
            .body(body)
        .when()
            .post("/api/login")
        .then()
            .statusCode(expectedStatus)
            .extract().response();

        if (expectedError != null) {
            response.then().body("error", containsString(expectedError));
        } else {
            response.then().body("token", notNullValue());
        }
    }
}
