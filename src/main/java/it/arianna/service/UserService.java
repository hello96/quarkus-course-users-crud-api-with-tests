package it.arianna.service;

import java.util.List;
import org.jboss.logging.Logger;
import io.quarkus.cache.CacheInvalidate;
import io.quarkus.cache.CacheResult;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.panache.common.Page;
import it.arianna.dto.UserCreateDTO;
import it.arianna.dto.UserDTO;
import it.arianna.dto.UserUpdateDTO;
import it.arianna.entity.User;
import it.arianna.mapper.UserMapper;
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

    private static final Logger LOG = Logger.getLogger(UserService.class);

    public List<UserDTO> list() {
        return userMapper.toDTOs(userRepository.listAll());
    }

    @CacheResult(cacheName = "user-cache")
    public UserDTO get(Long id) {
        try {
            LOG.info("Esecuzione di get(): " + id.toString());
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return userMapper.toDTO(userRepository.findByIdOptional(id).orElseThrow(NotFoundException::new));
    }

    // public UserDTO get(Long id) {
    // try {
    // LOG.info("Esecuzione di get(): " + id.toString());
    // Thread.sleep(2000);
    // } catch (InterruptedException e) {
    // // TODO Auto-generated catch block
    // e.printStackTrace();
    // }
    // return
    // userMapper.toDTO(userRepository.findByIdOptional(id).orElseThrow(NotFoundException::new));
    // }

    public List<UserDTO> search(String name, int page, int size) {
        PanacheQuery<User> query = userRepository.findByName(name).page(Page.of(page, size));

        return userMapper.toDTOs(query.list());
    }

    @Transactional
    public UserDTO create(UserCreateDTO userCreateDTO) {
        userRepository.findByEmail(userCreateDTO.email).ifPresent(u -> {
            throw new WebApplicationException("Email already in use: " + u.email, Response.Status.CONFLICT);
        });

        User user = userMapper.fromCreateDTO(userCreateDTO);
        userRepository.persistAndFlush(user);

        return userMapper.toDTO(user);
    }

    @Transactional
    public UserDTO update(UserUpdateDTO userUpdateDTO, Long id) {
        User existingUser = userRepository.findByIdOptional(id).orElseThrow(NotFoundException::new);

        if (userUpdateDTO.email != null) {
            userRepository.findByEmail(userUpdateDTO.email).ifPresent(u -> {
                if (!u.id.equals(existingUser.id)) {
                    throw new WebApplicationException("Email already in use: " + u.email, Response.Status.CONFLICT);
                }
            });
        }

        userMapper.merge(existingUser, userUpdateDTO);

        return userMapper.toDTO(existingUser);
    }

    @CacheInvalidate(cacheName = "user-cache")
    @Transactional
    public void delete(Long id) {
        if (!userRepository.deleteById(id)) {
            throw new NotFoundException();
        }
    }
}
