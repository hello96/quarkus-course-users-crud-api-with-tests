package it.arianna.repository;

import io.quarkus.hibernate.reactive.panache.PanacheQuery;
import io.quarkus.hibernate.reactive.panache.PanacheRepository;
import io.smallrye.mutiny.Uni;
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

    public Uni<User> findByEmail(String email) {
        return find("email", email).firstResult();
    }
}
