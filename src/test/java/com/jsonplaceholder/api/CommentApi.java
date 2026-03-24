package com.jsonplaceholder.api;

import io.restassured.response.Response;
import static io.restassured.RestAssured.given;
import io.restassured.specification.RequestSpecification;

public class CommentApi {
    private final RequestSpecification spec;

    public CommentApi(RequestSpecification spec) {
        this.spec = spec;
    }

    public Response getCommentsByPostId(int postId) {
        return given().spec(spec).when().get("/posts/" + postId + "/comments");
    }
}
