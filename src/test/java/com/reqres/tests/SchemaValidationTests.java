package com.reqres.tests;

import com.reqres.models.CreateUserRequest;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

public class SchemaValidationTests extends ApiBaseTest {

    @Test(description = "Test 1: Validate user list schema")
    public void testValidateUserListSchema() {
        given()
            .spec(requestSpec)
            .queryParam("page", 1)
        .when()
            .get("/api/users")
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .body(matchesJsonSchemaInClasspath("schemas/user-list-schema.json"));
    }

    @Test(description = "Test 2: Validate user detail schema")
    public void testValidateUserDetailSchema() {
        given()
            .spec(requestSpec)
        .when()
            .get("/api/users/2")
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .body(matchesJsonSchemaInClasspath("schemas/user-schema.json"));
    }

    @Test(description = "Test 3: Validate create user schema")
    public void testValidateCreateUserSchema() {
        CreateUserRequest request = new CreateUserRequest("Khoa", "Tester");
        
        given()
            .spec(requestSpec)
            .body(request)
        .when()
            .post("/api/users")
        .then()
            .spec(responseSpec)
            .statusCode(201)
            .body(matchesJsonSchemaInClasspath("schemas/create-user-schema.json"));
    }

    @Test(enabled = false, description = "Demo FAIL: Thêm field thừa/sai cấu trúc hoặc thiếu field")
    public void testFailSchemaValidation() {
        given()
            .spec(requestSpec)
        .when()
            .get("/api/users/2")
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .body(matchesJsonSchemaInClasspath("schemas/user-schema-fail.json"));
    }
}
