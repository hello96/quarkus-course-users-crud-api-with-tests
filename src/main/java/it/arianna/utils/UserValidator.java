package it.arianna.utils;

import it.arianna.dto.UserCreateDTO;

public class UserValidator {
    public static String validateCreate(UserCreateDTO in) {
        if (in.name == null || in.name.isBlank()) {
            throw new IllegalArgumentException("name is required");
        }

        if (in.email == null || !in.email.matches(".+@.+\\..+")) {
            throw new IllegalArgumentException("email is required");
        }

        return "All good :)";
    }
}
