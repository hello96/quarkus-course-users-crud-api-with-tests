package it.arianna.repository;

import java.util.Optional;

import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import it.arianna.entity.User;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class UserRepository implements PanacheRepository<User> {
    public PanacheQuery<User> findByName(String name) {
        if (name != null && !name.isBlank()) {
            return find("lower(name) like ?1", "%" + name.toLowerCase() + "%");
        }

        return findAll();
    }

    public Optional<User> findByEmail(String email) {
        return find("email", email).firstResultOptional();
    }
}
