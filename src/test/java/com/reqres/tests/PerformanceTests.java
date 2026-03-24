package com.reqres.tests;

import io.restassured.response.Response;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.testng.Assert.assertTrue;

public class PerformanceTests extends ApiBaseTest {

    @DataProvider(name = "slaScenarios")
    public Object[][] slaScenarios() {
        return new Object[][]{
            {"GET", "/api/users", 2000, 200},
            {"GET", "/api/users/2", 1500, 200},
            {"POST", "/api/users", 3000, 201},
            {"POST", "/api/login", 2000, 200},
            {"DELETE", "/api/users/2", 1000, 204}
        };
    }

    @Test(dataProvider = "slaScenarios", description = "Bài 5: Kiểm tra SLA cho từng API")
    public void testApiSLA(String method, String endpoint, int maxMs, int expectedStatus) {
        callApiAndVerifySla(method, endpoint, maxMs, expectedStatus);
    }

    //@Step("Gọi {method} {endpoint} - SLA: {maxMs}ms")
    public void callApiAndVerifySla(String method, String endpoint, int maxMs, int expectedStatus) {
        Map<String, String> body = new HashMap<>();
        if ("POST".equalsIgnoreCase(method)) {
            body.put("email", "eve.holt@reqres.in");
            body.put("password", "cityslicka");
            body.put("name", "Khoa");
            body.put("job", "Tester");
        }

        Response response = given()
            .spec(requestSpec)
            .body(body)
        .when()
            .request(method, endpoint)
        .then()
            .statusCode(expectedStatus)
            .extract().response();

        long responseTime = response.getTime();
        System.out.println("Endpoint: " + endpoint + " | Response time: " + responseTime + " ms");
        
        assertTrue(responseTime <= maxMs, "Response time " + responseTime + "ms exceeds SLA of " + maxMs + "ms");

        // Additional Functional Assertions
        if (endpoint.equals("/api/users") && method.equals("GET")) {
            response.then().body("data.size()", greaterThanOrEqualTo(1));
        } else if (endpoint.equals("/api/users/2") && method.equals("GET")) {
            response.then().body("data.id", equalTo(2));
        } else if (endpoint.equals("/api/users") && method.equals("POST")) {
            response.then().body("id", notNullValue());
        } else if (endpoint.equals("/api/login") && method.equals("POST")) {
            response.then().body("token", notNullValue());
        }
    }

    @Test(description = "Bài 5: Monitoring API stability - Chạy 10 lần")
    public void testApiMonitoring() {
        List<Long> times = new ArrayList<>();
        String endpoint = "/api/users";
        
        for (int i = 0; i < 10; i++) {
            long t = given().spec(requestSpec).get(endpoint).getTime();
            times.add(t);
        }

        long min = times.stream().min(Long::compare).get();
        long max = times.stream().max(Long::compare).get();
        double avg = times.stream().mapToLong(Long::longValue).average().orElse(0.0);

        System.out.println("Monitoring results for " + endpoint + ":");
        System.out.println("Min: " + min + " ms");
        System.out.println("Max: " + max + " ms");
        System.out.println("Average: " + String.format("%.2f", avg) + " ms");
    }
}
