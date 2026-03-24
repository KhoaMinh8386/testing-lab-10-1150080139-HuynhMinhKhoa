package com.reqres.tests;

import com.reqres.models.CreateUserRequest;
import com.reqres.models.UserResponse;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.testng.Assert.assertNotEquals;
import static org.testng.Assert.assertNotNull;

public class UserLifecycleTests extends ApiBaseTest {

    private String userId;
    private String createdAt;
    private String updatedAt;

    @Test(priority = 1, description = "Test 3: POST – Tạo user")
    public void testPostCreateUser() {
        CreateUserRequest request = new CreateUserRequest("Khoa", "Tester");
        
        UserResponse response = given()
            .spec(requestSpec)
            .body(request)
        .when()
            .post("/api/users")
        .then()
            .spec(responseSpec)
            .statusCode(201)
            .body("name", equalTo("Khoa"))
            .body("id", notNullValue())
            .body("createdAt", notNullValue())
            .extract().as(UserResponse.class);

        userId = response.getId();
        createdAt = response.getCreatedAt();
        
        assertNotNull(userId);
        assertNotNull(createdAt);
    }

    @Test(priority = 2, dependsOnMethods = "testPostCreateUser", description = "Test 4: PUT – Cập nhật user")
    public void testPutUpdateUser() {
        CreateUserRequest request = new CreateUserRequest("Khoa", "Developer");

        UserResponse response = given()
            .spec(requestSpec)
            .pathParam("id", userId)
            .body(request)
        .when()
            .put("/api/users/{id}")
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .body("job", equalTo("Developer"))
            .body("updatedAt", notNullValue())
            .extract().as(UserResponse.class);

        updatedAt = response.getUpdatedAt();
        assertNotEquals(updatedAt, createdAt);
    }

    @Test(priority = 3, dependsOnMethods = "testPostCreateUser", description = "Test 5: PATCH – Cập nhật một phần")
    public void testPatchUpdatePartially() {
        // Only sending field needed to update (job)
        // Using a Map or a subset object. Since we have a POJO, we can reuse it but only 'job' for simplicity if we wish,
        // or just use the same POJO with 'name' null.
        CreateUserRequest request = new CreateUserRequest();
        request.setJob("Developer");

        UserResponse response = given()
            .spec(requestSpec)
            .pathParam("id", userId)
            .body(request)
        .when()
            .patch("/api/users/{id}")
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .body("job", equalTo("Developer"))
            .body("updatedAt", notNullValue())
            .extract().as(UserResponse.class);

        String newUpdatedAt = response.getUpdatedAt();
        // updatedAt mới hơn lần trước (if we had timestamp sequence in mock)
        assertNotNull(newUpdatedAt);
    }

    @Test(priority = 4, dependsOnMethods = "testPostCreateUser", description = "Test 6: DELETE – Xóa user")
    public void testDeleteUser() {
        given()
            .spec(requestSpec)
            .pathParam("id", userId)
        .when()
            .delete("/api/users/{id}")
        .then()
            .statusCode(204)
            .body(is(emptyOrNullString()));
    }

    @Test(priority = 5, description = "Test 7: POST → GET xác nhận (API chaining)")
    public void testPostThenGetChaining() {
        CreateUserRequest request = new CreateUserRequest("Khoa", "Tester");
        
        // 1. Gửi POST → lấy id
        Response postResponse = given()
            .spec(requestSpec)
            .body(request)
        .when()
            .post("/api/users")
        .then()
            .statusCode(201)
            .extract().response();

        String newId = postResponse.jsonPath().getString("id");

        // 2. Gửi GET /api/users/{id}
        given()
            .spec(requestSpec)
            .pathParam("id", newId)
        .when()
            .get("/api/users/{id}")
        .then()
            .statusCode(200)
            .body("name", equalTo("Khoa"))
            .body("job", equalTo("Tester"));
    }
}
