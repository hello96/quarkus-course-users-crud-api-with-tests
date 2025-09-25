package it.arianna.entity;

import io.quarkus.hibernate.reactive.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Entity
public class User extends PanacheEntity {
    @NotBlank
    @Column(nullable = false, length = 80)
    public String name;

    @Email
    @NotBlank
    @Column(nullable = false, unique = true, length = 100)
    public String email;

    @Column(nullable = false)
    public Boolean active = true;
}
