package it.arianna.unit;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import it.arianna.dto.UserCreateDTO;
import it.arianna.utils.UserValidator;

public class UserValidatorTest {
    @Test
    void throwsWhenInvalidEmail() {
        UserCreateDTO in = new UserCreateDTO();
        in.name = "Mario";
        in.email = "prova";

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> UserValidator.validateCreate(in));
        assertTrue(exception.getMessage().contains("email is required"));
    }

    @Test
    void throwsWhenInvalidName() {
        UserCreateDTO in = new UserCreateDTO();
        in.name = "";
        in.email = "boh";

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> UserValidator.validateCreate(in));
        assertTrue(exception.getMessage().contains("name is required"));
    }

    @Test
    void verifyAllGood() {
        UserCreateDTO in = new UserCreateDTO();
        in.name = "Mario";
        in.email = "a@a.it";

        String result = UserValidator.validateCreate(in);

        assertTrue(result.contains("All good"));
    }
}
