package it.arianna.dto;

import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class UserCreateDTO {
    @NotBlank
    @Length(min = 2, max = 80)
    public String name;

    @Email
    @NotBlank
    @Length(min = 2, max = 100)
    public String email;
}
