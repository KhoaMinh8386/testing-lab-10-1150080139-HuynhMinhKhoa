package com.jsonplaceholder.tests;

import com.jsonplaceholder.base.JsonPlaceholderBaseTest;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.*;

public class CommentApiTest extends JsonPlaceholderBaseTest {

    @Test(description = "Test GET /posts/1/comments - Should return 5 comments")
    @Description("Verify comment count and structure for a specific post")
    public void testGetCommentsByPostId_shouldReturn5Comments() {
        Response response = commentApi.getCommentsByPostId(1);
        verifyComments(response, 1, 5);
    }

    @Step("Verify comments list for postId {postId} has size {size}")
    private void verifyComments(Response response, int postId, int size) {
        response.then().log().all()
            .spec(responseSpec)
            .statusCode(200)
            .body("size()", equalTo(size))
            .body("postId", everyItem(equalTo(postId)))
            .body("id", everyItem(notNullValue()))
            .body("name", everyItem(notNullValue()))
            .body("email", everyItem(notNullValue()))
            .body("body", everyItem(notNullValue()));
        System.out.println("Verified 5 comments for post 1.");
    }
}
