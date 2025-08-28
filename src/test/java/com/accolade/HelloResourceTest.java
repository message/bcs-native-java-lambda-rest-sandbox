package com.accolade;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;

@QuarkusTest
public class HelloResourceTest {

    @Test
    public void testHelloEndpoint() {
        given()
          .when().get("/hello")
          .then()
             .statusCode(200)
             .body(is("Hello from AWS Lambda!"));
    }

    @Test
    public void testHelloNameEndpoint() {
        given()
          .when().get("/hello/Accolade")
          .then()
             .statusCode(200)
             .body(is("Hello Accolade from AWS Lambda!"));
    }

}