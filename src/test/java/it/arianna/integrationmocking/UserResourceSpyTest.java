package it.arianna.integrationmocking;

import static io.restassured.RestAssured.given;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.hamcrest.CoreMatchers.is;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.mockito.InjectSpy;
import io.smallrye.mutiny.Uni;
import it.arianna.dto.UserDTO;
import it.arianna.service.UserService;

@QuarkusTest
public class UserResourceSpyTest {
    @InjectSpy
    UserService service;

    @Test
    void getUserOk() {
        UserDTO dto = new UserDTO();
        dto.name = "Mario";

        doReturn(Uni.createFrom().item(dto)).when(service).get(99L);

        given().when().get("/user/99").then().statusCode(200).body("name", is("Mario"));

        verify(service).get(99L);
    }
}
