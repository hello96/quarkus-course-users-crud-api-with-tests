package it.arianna.integrationmocking;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;

import org.junit.jupiter.api.Test;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import it.arianna.dto.UserDTO;
import it.arianna.service.UserService;

import static org.hamcrest.CoreMatchers.is;
import static org.mockito.Mockito.when;

@QuarkusTest
public class UserResourceMockTest {
    @InjectMock
    UserService service;

    @Test
    void getUserOk() {
        UserDTO dto = new UserDTO();
        dto.name = "Mario";

        when(service.get(1L)).thenReturn(dto);

        given().when().get("/user/1").then().statusCode(200).body("name", is("Mario"));
    }
}
