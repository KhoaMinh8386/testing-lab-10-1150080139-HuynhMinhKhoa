package com.jsonplaceholder.tests;

import com.jsonplaceholder.base.JsonPlaceholderBaseTest;
import com.jsonplaceholder.models.PostRequest;
import com.jsonplaceholder.models.PostResponse;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.*;

public class PostApiTest extends JsonPlaceholderBaseTest {

    @Test(description = "Test GET /posts - Should return 100 posts")
    @Description("Verify count and schema of all posts")
    public void testGetPosts_shouldReturn100Posts() {
        Response response = postApi.getAllPosts();
        verifyListResponse(response, 200, 100);
    }

    @DataProvider(name = "postIdProvider")
    public Object[][] postIdProvider() {
        return new Object[][]{ {1}, {2}, {3} };
    }

    @Test(dataProvider = "postIdProvider", description = "Test GET /posts/{id} - Data Driven")
    @Description("Verify specific post details and schema using DataProvider")
    public void testGetPostById_shouldReturnValidPost(int id) {
        Response response = postApi.getPostById(id);
        verifyPostDetails(response, id);
    }

    @Test(description = "Test POST /posts - Should create new post")
    @Description("Verify 201 Created and data reflection")
    public void testCreatePost_shouldReturn201AndValidData() {
        PostRequest pr = new PostRequest("REST Assured Pro", "Comprehensive API Testing Lab", 1);
        Response response = postApi.createPost(pr);
        
        response.then().log().all()
            .spec(responseSpec)
            .statusCode(201)
            .body("id", notNullValue())
            .body("title", equalTo(pr.getTitle()))
            .body("body", equalTo(pr.getBody()))
            .body("userId", equalTo(pr.getUserId()));
            
        PostResponse respObj = response.as(PostResponse.class);
        System.out.println("Created post ID: " + respObj.getId());
    }

    @Test(description = "Test PUT /posts/1 - Should update post")
    @Description("Verify update status and data matching")
    public void testUpdatePost_shouldReturn200AndUpdatedData() {
        PostRequest pr = new PostRequest("Updated Title", "Updated Body Content", 1);
        Response response = postApi.updatePost(1, pr);
        
        response.then().spec(responseSpec)
            .statusCode(200)
            .body("title", equalTo(pr.getTitle()))
            .body("body", equalTo(pr.getBody()));
    }

    @Test(description = "Test DELETE /posts/1")
    @Description("Verify delete response is success (200)")
    public void testDeletePost_shouldReturn200() {
        Response response = postApi.deletePost(1);
        response.then().spec(responseSpec).statusCode(200);
    }

    @Step("Verify list response status {status} and size {size}")
    private void verifyListResponse(Response response, int status, int size) {
        response.then().spec(responseSpec)
            .statusCode(status)
            .body("size()", equalTo(size))
            .body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/PostListSchema.json"));
        System.out.println("Response time: " + response.time() + " ms");
    }

    @Step("Verify single post ID {id} and schema")
    private void verifyPostDetails(Response response, int id) {
        response.then().spec(responseSpec)
            .statusCode(200)
            .body("id", equalTo(id))
            .body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/PostSchema.json"));
    }
}
