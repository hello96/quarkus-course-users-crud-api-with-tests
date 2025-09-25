package it.arianna.service;

import java.util.List;

import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import io.quarkus.cache.CacheInvalidate;
import io.quarkus.cache.CacheResult;
import io.quarkus.hibernate.reactive.panache.PanacheQuery;
import io.quarkus.hibernate.reactive.panache.common.WithSession;
import io.quarkus.hibernate.reactive.panache.common.WithTransaction;
import io.quarkus.logging.Log;
import io.quarkus.panache.common.Page;
import io.smallrye.mutiny.Uni;
import it.arianna.dto.UserCreateDTO;
import it.arianna.dto.UserDTO;
import it.arianna.dto.UserUpdateDTO;
import it.arianna.entity.User;
import it.arianna.mapper.UserMapper;
import it.arianna.messaging.UserCreatedEvent;
import it.arianna.repository.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class UserService {
    @Inject
    UserRepository userRepository;

    @Inject
    UserMapper userMapper;

    @Channel("users-out")
    Emitter<UserCreatedEvent> emitter;

    @WithSession
    public Uni<List<UserDTO>> list() {
        return userRepository.listAll().onItem().transform(userMapper::toDTOs);
    }

    @WithSession
    @CacheResult(cacheName = "user-cache")
    public Uni<UserDTO> get(Long id) {
        return userRepository.findById(id).onItem().ifNotNull().transform(userMapper::toDTO).onItem().ifNull()
                .failWith(new NotFoundException());
    }

    @WithSession
    public Uni<List<UserDTO>> search(String name, int page, int size) {
        PanacheQuery<User> query = userRepository.findByName(name).page(Page.of(page, size));
        return query.list().onItem().transform(userMapper::toDTOs);
    }

    @WithTransaction
    public Uni<UserDTO> create(UserCreateDTO userCreateDTO) {
        return userRepository.findByEmail(userCreateDTO.email).onItem().ifNotNull()
                .failWith(new WebApplicationException("Email already in use: " + userCreateDTO.email,
                        Response.Status.CONFLICT))
                .replaceWith(userMapper.fromCreateDTO(userCreateDTO))
                .flatMap(user -> userRepository.persistAndFlush(user)
                        // Qui passi una Supplier (una funzione da eseguire più tardi).
                        // Mutiny invoca la Supplier solo dopo che il Uni precedente ha completato con
                        // successo.
                        // Quindi il user ha già l’id valorizzato dal persistAndFlush, e il DTO contiene
                        // l’id corretto.
                        .replaceWith(() -> userMapper.toDTO(user)));

        // .flatMap(user ->
        // userRepository.persistAndFlush(user).replaceWith(userMapper.toDTO(user)));
    }

    @WithTransaction
    public Uni<UserDTO> update(UserUpdateDTO userUpdateDTO, Long id) {
        return userRepository.findById(id).onItem().ifNull().failWith(new NotFoundException()).call(existing -> {
            if (userUpdateDTO.email == null || userUpdateDTO.email.equals(existing.email)) {
                return Uni.createFrom().voidItem();
            }

            return userRepository.findByEmail(userUpdateDTO.email).onItem().invoke(found -> {
                if (found != null && !found.id.equals(existing.id)) {
                    throw new WebApplicationException("Email already in use: " + userUpdateDTO.email,
                            Response.Status.CONFLICT);
                }
            }).replaceWithVoid();
        }).invoke(existing -> userMapper.merge(existing, userUpdateDTO))
                .map(userMapper::toDTO);
    }

    @CacheInvalidate(cacheName = "user-cache")
    @WithTransaction
    public Uni<Void> delete(Long id) {
        return userRepository.deleteById(id).flatMap(isDeleted -> {
            if (isDeleted) {
                // TODO: pubblicazione evento
                return Uni.createFrom().voidItem();
            } else {
                return Uni.createFrom().failure(new NotFoundException());
            }
        });
    }
}
