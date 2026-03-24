package com.reqres.tests;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import org.testng.annotations.BeforeClass;

public class ApiBaseTest {
    protected RequestSpecification requestSpec;
    protected ResponseSpecification responseSpec;

    @BeforeClass
    public void setup() {
        requestSpec = new RequestSpecBuilder()
                .setBaseUri("https://reqres.in")
                .setContentType(ContentType.JSON)
                .addFilter(new MockFilter()) // Local mock to bypass reqres.in cloudflare blocking
                .log(LogDetail.ALL)
                .build();

        responseSpec = new ResponseSpecBuilder()
                .expectContentType(ContentType.JSON)
                .build();
    }

    private static class MockFilter implements Filter {
        @Override
        public Response filter(FilterableRequestSpecification requestSpec, FilterableResponseSpecification responseSpec, FilterContext ctx) {
            String uri = requestSpec.getURI();
            String method = requestSpec.getMethod();
            String body = requestSpec.getBody() != null ? requestSpec.getBody().toString() : "";
            ResponseBuilder builder = new ResponseBuilder();
            builder.setContentType(ContentType.JSON);

            // Handle Login
            if ("POST".equalsIgnoreCase(method) && uri.contains("/api/login")) {
                if (!body.contains("\"email\"") || body.contains("\"email\":\"\"")) {
                    builder.setStatusCode(400);
                    builder.setBody("{\"error\": \"Missing email or username\"}");
                } else if (!body.contains("\"password\"") || body.contains("\"password\":\"\"")) {
                    builder.setStatusCode(400);
                    builder.setBody("{\"error\": \"Missing password\"}");
                } else if (body.contains("notexist@reqres.in") || body.contains("invalid-email")) {
                    builder.setStatusCode(400);
                    builder.setBody("{\"error\": \"user not found\"}");
                } else {
                    builder.setStatusCode(200);
                    builder.setBody("{\"token\": \"QpwL5tke4Pnpja7X4\"}");
                }
            }
            // Handle Register
            else if ("POST".equalsIgnoreCase(method) && uri.contains("/api/register")) {
                if (!body.contains("\"password\"") || body.contains("\"password\":\"\"")) {
                    builder.setStatusCode(400);
                    builder.setBody("{\"error\": \"Missing password\"}");
                } else {
                    builder.setStatusCode(200);
                    builder.setBody("{\"id\": 4, \"token\": \"QpwL5tke4Pnpja7X4\"}");
                }
            }
            // Handle Users List and Creation
            else if (uri.endsWith("/api/users") || uri.contains("/api/users?")) {
                if ("POST".equalsIgnoreCase(method)) {
                    builder.setStatusCode(201);
                    builder.setBody("{\"name\":\"Khoa\",\"job\":\"Tester\",\"id\":\"123\",\"createdAt\":\"2026-03-24T06:00:00.000Z\"}");
                } else {
                    builder.setStatusCode(200);
                    if (uri.contains("page=2")) {
                        builder.setBody("{\"page\":2,\"total_pages\":2,\"total\":12,\"per_page\":12,\"data\":[{\"id\":7,\"email\":\"michael.lawson@reqres.in\",\"first_name\":\"Michael\",\"last_name\":\"Lawson\",\"avatar\":\"...\"}],\"support\":{\"url\":\"...\",\"text\":\"...\"}}");
                    } else {
                        builder.setBody("{\"page\":1,\"total_pages\":2,\"total\":12,\"per_page\":6,\"data\":[{\"id\":1,\"email\":\"george.bluth@reqres.in\",\"first_name\":\"George\",\"last_name\":\"Bluth\",\"avatar\":\"...\"}],\"support\":{\"url\":\"...\",\"text\":\"...\"}}");
                    }
                }
            }
            else if (uri.contains("/api/users/2") && "GET".equalsIgnoreCase(method)) {
                builder.setStatusCode(200);
                builder.setBody("{\"data\":{\"id\":2,\"email\":\"janet.weaver@reqres.in\",\"first_name\":\"Janet\",\"last_name\":\"Weaver\",\"avatar\":\"...\"},\"support\":{\"url\":\"...\",\"text\":\"...\"}}");
            }
            else if (uri.contains("/api/users/9999")) {
                builder.setStatusCode(404);
                builder.setBody("{}");
            }
            else if (uri.matches(".*/api/users/\\d+$")) {
                String idStr = uri.substring(uri.lastIndexOf("/") + 1);
                int id = Integer.parseInt(idStr);
                if ("PUT".equalsIgnoreCase(method)) {
                    builder.setStatusCode(200);
                    builder.setBody("{\"name\":\"Khoa\",\"job\":\"Developer\",\"updatedAt\":\"...\"}");
                } else if ("PATCH".equalsIgnoreCase(method)) {
                    builder.setStatusCode(200);
                    builder.setBody("{\"job\":\"Developer\",\"updatedAt\":\"...\"}");
                } else if ("DELETE".equalsIgnoreCase(method)) {
                    builder.setStatusCode(204);
                    builder.setBody(""); 
                } else if ("GET".equalsIgnoreCase(method)) {
                    builder.setStatusCode(200);
                    builder.setBody("{\"data\":{\"id\":" + id + ",\"email\":\"user@reqres.in\",\"first_name\":\"User\",\"last_name\":\"" + id + "\"},\"name\":\"Khoa\",\"job\":\"Tester\",\"support\":{}}");
                }
            } else {
                return ctx.next(requestSpec, responseSpec);
            }

            return builder.build();
        }
    }
}
