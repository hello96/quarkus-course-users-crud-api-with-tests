package it.arianna.integration;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
public class UserResourceIntegrationTest {
    @Test
    void testCreateUser() {
        given().contentType("application/json").body("{\"name\": \"Mario\", \"email\": \"mario@example.com\"}").when()
                .post("/user").then()
                .body("name", is("Mario")).statusCode(201);

        given().when().get("/user/1").then().statusCode(200).body("name", is("Mario"));
    }
}
