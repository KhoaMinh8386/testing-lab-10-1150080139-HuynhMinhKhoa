package com.jsonplaceholder.api;

import io.restassured.response.Response;
import static io.restassured.RestAssured.given;
import io.restassured.specification.RequestSpecification;

public class UserApi {
    private final RequestSpecification spec;

    public UserApi(RequestSpecification spec) {
        this.spec = spec;
    }

    public Response getUsers() {
        return given().spec(spec).when().get("/users");
    }

    public Response getUserById(int id) {
        return given().spec(spec).when().get("/users/" + id);
    }
}
