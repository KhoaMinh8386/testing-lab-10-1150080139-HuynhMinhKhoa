package com.jsonplaceholder.base;

import com.jsonplaceholder.api.CommentApi;
import com.jsonplaceholder.api.PostApi;
import com.jsonplaceholder.api.UserApi;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import org.testng.annotations.BeforeClass;

import static org.hamcrest.Matchers.lessThan;

public class JsonPlaceholderBaseTest {
    protected static RequestSpecification requestSpec;
    protected static ResponseSpecification responseSpec;
    protected PostApi postApi;
    protected UserApi userApi;
    protected CommentApi commentApi;

    @BeforeClass
    public void setup() {
        requestSpec = new RequestSpecBuilder()
                .setBaseUri("https://jsonplaceholder.typicode.com")
                .setContentType(ContentType.JSON)
                .build();

        responseSpec = new ResponseSpecBuilder()
                .expectContentType(ContentType.JSON)
                .expectResponseTime(lessThan(3000L))
                .build();

        postApi = new PostApi(requestSpec);
        userApi = new UserApi(requestSpec);
        commentApi = new CommentApi(requestSpec);
    }
}
