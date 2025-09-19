package it.arianna.dto;

import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.Email;

public class UserUpdateDTO {
    @Length(min = 2, max = 80)
    public String name;

    @Email
    @Length(min = 2, max = 100)
    public String email;

    public Boolean active;
}
