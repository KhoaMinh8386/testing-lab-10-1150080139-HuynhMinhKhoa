package com.jsonplaceholder.api;

import com.jsonplaceholder.models.PostRequest;
import io.restassured.response.Response;
import static io.restassured.RestAssured.given;
import io.restassured.specification.RequestSpecification;

public class PostApi {
    private final RequestSpecification spec;

    public PostApi(RequestSpecification spec) {
        this.spec = spec;
    }

    public Response getAllPosts() {
        return given().spec(spec).when().get("/posts");
    }

    public Response getPostById(int id) {
        return given().spec(spec).when().get("/posts/" + id);
    }

    public Response createPost(PostRequest body) {
        return given().spec(spec).body(body).when().post("/posts");
    }

    public Response updatePost(int id, PostRequest body) {
        return given().spec(spec).body(body).when().put("/posts/" + id);
    }

    public Response deletePost(int id) {
        return given().spec(spec).when().delete("/posts/" + id);
    }
}
