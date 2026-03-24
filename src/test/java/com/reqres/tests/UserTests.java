package com.reqres.tests;

import io.restassured.http.ContentType;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class UserTests extends ApiBaseTest {

    @Test(description = "Test 1: GET list users page 1")
    public void testGetUsersPage1() {
        given()
            .spec(requestSpec)
            .queryParam("page", 1)
        .when()
            .get("/api/users")
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .body("page", equalTo(1))
            .body("total_pages", greaterThan(0))
            .body("data.size()", greaterThanOrEqualTo(1));
    }

    @Test(description = "Test 2: GET list users page 2")
    public void testGetUsersPage2() {
        given()
            .spec(requestSpec)
            .queryParam("page", 2)
        .when()
            .get("/api/users")
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .body("page", equalTo(2))
            .body("data", everyItem(allOf(
                    hasKey("id"),
                    hasKey("email"),
                    hasKey("first_name"),
                    hasKey("last_name"),
                    hasKey("avatar")
            )));
    }

    @Test(description = "Test 3: GET user by ID 3")
    public void testGetUserById3() {
        given()
            .spec(requestSpec)
        .when()
            .get("/api/users/3")
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .body("data.id", equalTo(3))
            .body("data.email", containsString("@reqres.in"))
            .body("data.first_name", not(emptyOrNullString()));
    }

    @Test(description = "Test 4: GET user ID 9999 (Non-existent)")
    public void testGetUserNotFound() {
        given()
            .spec(requestSpec)
        .when()
            .get("/api/users/9999")
        .then()
            .statusCode(404)
            .body("$", is(anEmptyMap()));
    }
}
